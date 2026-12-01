package com.lmda.app.model;

import com.lmda.app.mock.cricketmatch.constant.MatchStatus;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "matches")
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Match {

  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Id
  private Long id;

  @Column(unique = true, nullable = false)
  private String name;

  @Setter
  @Enumerated(EnumType.STRING)
  private MatchStatus status;

  @Column(name = "primary_provider")
  private String primaryProvider;
}
