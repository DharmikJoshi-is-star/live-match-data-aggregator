package com.lmda.app.model;

import com.lmda.app.mock.cricketmatch.constant.MatchStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "matches")
@Getter
@AllArgsConstructor
public class Match {

  @GeneratedValue(strategy = GenerationType.AUTO)
  @Id
  private Long id;

  private String name;

  @Setter
  private MatchStatus status;

  @Column(name = "primary_provider")
  private String primaryProvider;
}
