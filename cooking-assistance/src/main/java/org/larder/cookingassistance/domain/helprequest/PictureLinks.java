package org.larder.cookingassistance.domain.helprequest;

import java.net.URI;
import java.util.List;

/** Which picture links a request or an answer may carry (INV-38) and what any such link must be. */
final class PictureLinks {

  // INV-38: a request or an answer carries at most 10 pictures (glossary Picture 0..10)
  private static final int MAX_PICTURES = 10;
  private static final int MAX_PICTURE_LINK_LENGTH = 2048;

  private PictureLinks() {}

  // INV-38: a request or an answer carries at most 10 pictures, each an https link
  // (security review SEC-07) of at most 2048 characters (SEC-24, step 3 r26)
  static void ensureMayBeAttached(List<URI> pictures) {
    if (pictures.size() > MAX_PICTURES) {
      throw new TooManyPictures();
    }
    ensureSecureAndShortEnough(pictures);
  }

  // SEC-07, SEC-24: every link is an https link of at most 2048 characters (also INV-33)
  static void ensureSecureAndShortEnough(List<URI> links) {
    if (!links.stream().allMatch(PictureLinks::isSecure)) {
      throw new PictureLinkNotSecure();
    }
    if (links.stream().anyMatch(PictureLinks::isTooLong)) {
      throw new PictureLinkTooLong();
    }
  }

  // SEC-24: a link is too long beyond 2048 characters
  private static boolean isTooLong(URI link) {
    return link.toString().length() > MAX_PICTURE_LINK_LENGTH;
  }

  // SEC-07: a link is secure when it is an https link
  private static boolean isSecure(URI link) {
    return "https".equalsIgnoreCase(link.getScheme());
  }
}
