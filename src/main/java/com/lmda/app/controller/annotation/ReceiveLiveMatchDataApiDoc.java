package com.lmda.app.controller.annotation;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Operation(
    summary = "Receive a provider A event",
    description =
        "snapshot or commentary can be missing. Response is sent only after data is saved in DB,"
            + " so a retry with the same deliveryId is always safe.")
@ApiResponses({
  @ApiResponse(
      responseCode = "200",
      description =
          "{\"status\":\"acknowledged\"} saved, or {\"status\":\"duplicate\"} same"
              + " deliveryId already processed and nothing changed"),
  @ApiResponse(responseCode = "400", description = "provider or deliveryId missing, don't retry"),
  @ApiResponse(responseCode = "500", description = "Not saved, retry with the same deliveryId")
})
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ReceiveLiveMatchDataApiDoc {}
