package org.larder.cookingassistance.domain.helprequest;

import java.util.Optional;

/** Who gives a Help: a kind of provider and, for a person, who they are. */
public record HelpProvider(HelpProviderType type, Optional<CookId> person) {

  public static HelpProvider grandmaAvatar() {
    return new HelpProvider(HelpProviderType.GRANDMA_AVATAR, Optional.empty());
  }

  /** The Chef picked by name for a meal plan (US-CA-01 R4). */
  public static HelpProvider chef(CookId chef) {
    return new HelpProvider(HelpProviderType.CHEF, Optional.of(chef));
  }

  public static HelpProvider community(CookId member) {
    return new HelpProvider(HelpProviderType.COMMUNITY, Optional.of(member));
  }
}
