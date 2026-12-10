package org.larder.cookingassistance.domain.helprequest;

import java.net.URI;
import java.util.List;

/** Which picture links a request or an answer may carry (INV-38) and when a link is secure. */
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
    if (!pictures.stream().allMatch(PictureLinks::isSecure)) {
      throw new PictureLinkNotSecure();
    }
    if (pictures.stream().anyMatch(PictureLinks::isTooLong)) {
      throw new PictureLinkTooLong();
    }
  }

  // SEC-24: a link is too long beyond 2048 characters
  static boolean isTooLong(URI link) {
    return link.toString().length() > MAX_PICTURE_LINK_LENGTH;
  }

  // SEC-07: a link is secure when it is an https link
  static boolean isSecure(URI link) {
    return "https".equalsIgnoreCase(link.getScheme());
  }
}
