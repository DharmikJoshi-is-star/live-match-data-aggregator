package com.lmda.app.constants;

import java.util.Arrays;
import java.util.Optional;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Provider {
  PROVIDER_A("provider-a", true, "PUSH"),
  PROVIDER_B("provider-b", false, "POLL");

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

  public static Provider getSecondaryProvider() {
    for (Provider provider : Provider.values()) {
      if (!provider.isPrimary()) {
        return provider;
      }
    }
    return PROVIDER_A;
  }

  public static Provider getByName(String providerName) {
    return Arrays.stream(Provider.values())
        .filter(provider -> provider.getName().equalsIgnoreCase(providerName))
        .findFirst()
        .orElseThrow(() -> new RuntimeException("Unknow provider name: " + providerName));
  }
}
