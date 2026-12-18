package org.larder;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import org.apache.catalina.connector.Request;
import org.apache.catalina.connector.Response;
import org.apache.catalina.core.StandardHost;
import org.apache.catalina.valves.ErrorReportValve;
import org.larder.cookingassistance.adapter.in.rest.ContainerProblems;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Errors Tomcat answers before Spring sees the request (a header line breaking RFC 9112, say) are
 * Problem Details too, never Tomcat's HTML page (step 12, Schemathesis).
 */
@Configuration(proxyBeanMethods = false)
class ProblemErrorReports {

  @Bean
  WebServerFactoryCustomizer<TomcatServletWebServerFactory> problemErrorReportValve() {
    return factory ->
        factory.addContextCustomizers(
            context ->
                ((StandardHost) context.getParent())
                    .setErrorReportValveClass(ProblemErrorReportValve.class.getName()));
  }

  /** Writes an error without a body as application/problem+json, like the module's Problems. */
  public static class ProblemErrorReportValve extends ErrorReportValve {

    @Override
    protected void report(Request request, Response response, Throwable throwable) {
      int status = response.getStatus();
      if (status < 400 || response.getContentWritten() > 0 || !response.setErrorReported()) {
        return;
      }
      try {
        response.setContentType("application/problem+json");
        // ADR0019, backlog #9: Allow names the spec's methods for the path, not Tomcat's
        if (status == 405) {
          response.setHeader("Allow", ContainerProblems.allowFor(request.getRequestURI()));
        }
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        Writer writer = response.getReporter();
        if (writer != null) {
          writer.write(problem(status));
        }
      } catch (IOException | IllegalStateException e) {
        // the response is already gone; nothing more to report
      }
    }

    /** The error map's entry for a status the container answers itself (backlog #9, P1-P3). */
    static String problem(int status) {
      return ContainerProblems.json(status);
    }
  }
}
