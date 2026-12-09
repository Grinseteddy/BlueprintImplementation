package org.larder.cookingassistance.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * A test context without a broker container never reaches for the default broker on localhost:5672,
 * where another broker may refuse the login and fail the context (step 7, planned for step 12).
 */
@SpringBootTest(classes = PersistenceTestApplication.class)
@Import(PostgresTestContainer.class)
class NoBrokerFallbackIT {

  @Autowired RabbitListenerEndpointRegistry listeners;

  @DisplayName(
      "a context without a broker container starts no listener container (the Grandma listener would reach for localhost:5672)")
  @Test
  void noListenerStartsWithoutABrokerContainer() {
    assertThat(listeners.getListenerContainers())
        .isNotEmpty()
        .noneMatch(container -> container.isRunning());
  }
}
