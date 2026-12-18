/**
 * Frontend configuration.
 *
 * apiBaseUrl points at the Spring Boot backend. Change the port/host here if the
 * backend runs somewhere else. The backend must list this app's origin in
 * app.cors.allowed-origins (see backend/src/main/resources/application.yml).
 */
export const environment = {
  production: false,
  apiBaseUrl: 'http://localhost:8081/api'
};
