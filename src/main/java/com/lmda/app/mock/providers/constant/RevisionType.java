package com.lmda.app.mock.providers.constant;

public enum RevisionType {
  SNAPSHOT,
  COMMENTARY;

  public RevisionType toggle() {
    if (this == SNAPSHOT) {
      return COMMENTARY;
    } else {
      return SNAPSHOT;
    }
  }
}
