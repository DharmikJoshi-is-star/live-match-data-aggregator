package com.lmda.app.constants;

import java.util.Optional;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Provider {
  PROVIDER_A("provider-a", true, "PUSH"),
  PROVIDER_B("provider-b", false, "PULL");

  private final String name;
  private final boolean isPrimary;
  private final String type;

  public static Optional<Provider> getPrimaryProvider() {
    for (Provider provider : Provider.values()) {
      if (provider.isPrimary()) {
        return Optional.of(provider);
      }
    }
    return Optional.empty();
  }

  public static Provider getFirstNonPrimaryProvider() {
    for (Provider provider : Provider.values()) {
      if (!provider.isPrimary()) {
        return provider;
      }
    }
    return null;
  }
}
