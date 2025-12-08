1. Order Service does
    Order Service needs to do 2 jobs:
    > Accept requests from the user
      .The user sends a request with a JWT token from Keycloak.
      .This token must be validated.
      .The roles inside the token decide whether the user can access the API.
    > Call Customer Service internally
      .Order Service needs customer details.
      .For that, it calls Customer Service using FeignClient.
      .The same JWT token must be forwarded to Customer Service.

2. FeignClient (not RestTemplate)
    How FeignClient works
        FeignClient lets you call other services as if they are normal Java methods:
          eg: customerClient.getByCustomerId("CUS123");
    Spring handles:
       . HTTP request creation
       . serialization/deserialization
       . headers
       . base URL
       . error handling 
       . Cleaner, declarative syntax
       . Automatic JSON serialization/deserialization
       . Built-in integration with Spring Cloud
       . Supports request interceptors
       . Less boilerplate 

RestTemplate Problems:
        With RestTemplate you would have to write:
        . Too much code.
        . No automatic mapping.
        . Verbose and outdated
        . Manual headers, entity, serialization
        . Not recommended by Spring anymore
        . Spring officially recommends Feign for microservices.
            eg :HttpHeaders headers = new HttpHeaders();
                headers.set("Authorization", token);
                HttpEntity<?> entity = new HttpEntity<>(headers);
                restTemplate.exchange(url, HttpMethod.GET, entity, Customer.class);
        . Feign reduces code, is cleaner, integrates better with Spring Cloud, and supports automatic token forwarding via interceptors.

RequestInterceptor:
        . When the user calls Order Service with a token, Customer Service also needs the same token.
        . Otherwise, Customer Service will return 401 Unauthorized.

        interceptor does this:
            . Reads the incoming request token:
                request.getHeader("Authorization")
            . Adds it to the Feign request:
                requestTemplate.header("Authorization", auth);
        Why?
            Without this interceptor, Order Service cannot call Customer Service securely. Token will be lost.

JwtAuthConverter:
        Keycloak sends a JWT like this:
            {
              "realm_access": {
                "roles": ["USER", "ADMIN"]
              }
            }
        . Spring Security does NOT know how to read Keycloak roles.
        . JwtAuthConverter tells Spring Security:
            “Use my custom role converter to extract roles from Keycloak token.”
        Why?
            Spring Security must understand the JWT to create the Authentication object.
            Without this, Spring cannot understand user roles from Keycloak.

KeycloakRoleConverter?
        Keycloak roles look like:
            "ADMIN"
            "USER"
        But Spring Security needs roles like:
            "ROLE_ADMIN"
            "ROLE_USER"

        This converter:
            . Reads realm_access.roles.
            . Adds "ROLE_" prefix
            . Converts them into Spring authorities
        Why?
            Without converting roles to Spring format, your authorization rules will never match, and every request will fail with 403.

SecurityConfig?
        This configuration defines your entire security behavior.
        What it does:
            1. Disables CSRF (because this is an API)
                csrf.disable();
            2. Defines which endpoints need authentication
                .requestMatchers("/public/**").permitAll()
            3. Protects order APIs
                .requestMatchers("/api/orders/**").authenticated()
            4. Enables JWT validation with your converter
                .jwtAuthenticationConverter(new JwtAuthConverter())
            Why?
                SecurityConfig wires your JWT logic, role conversion, token validation, and endpoint protection in one place.
                Without this, nothing is secured, and your custom converters won’t work.


     FeignClient :
         Makes microservice-to-microservice calls simpler
         Less boilerplate than RestTemplate
         Automatically handles headers, JSON, errors

     RequestInterceptor:
         Forwards the user's JWT token to Customer Service
         Without it, Customer Service rejects the request (401)

     JwtAuthConverter:
         Helps Spring read Keycloak JWT correctly
         Tells Spring how to convert the JWT into Authentication

     KeycloakRoleConverter:
         Keycloak roles → Spring Security roles (ROLE_USER, ROLE_ADMIN)
         Without this: 403 for all protected endpoints

     SecurityConfig :
         Defines which paths are public/protected
         Enables JWT validation
         Applies the custom role converter



                         ┌──────────────────────────────┐
                         │          USER (Client)       │
                         │   Sends request with JWT     │
                         │   Authorization: Bearer XYZ  │
                         └───────────────┬──────────────┘
                                         │
                                         ▼
                         ┌────────────────────────────────┐
                         │        ORDER SERVICE           │
                         │────────────────────────────────│
                         │ 1. SecurityConfig checks       │
                         │    - Is JWT valid?             │
                         │    - Is signature valid?       │
                         │                                │
                         │ 2. JwtAuthConverter            │
                         │    - Reads JWT                 │
                         │    - Delegates to role converter│
                         │                                │
                         │ 3. KeycloakRoleConverter       │
                         │    - Extracts roles:           │
                         │        realm_access.roles      │
                         │    - Converts to: ROLE_ADMIN   │
                         │      ROLE_USER                 │
                         │                                │
                         │ 4. User is now authenticated   │
                         │                                │
                         │ 5. Order Service now calls     │
                         │    Customer Service using      │
                         │    FeignClient                 │
                         │                                │
                         │ 6. RequestInterceptor          │
                         │    - Reads incoming JWT        │
                         │    - Adds it to Feign request  │
                         │    ➜ Authorization: Bearer XYZ │
                         └───────────────┬────────────────┘
                                         │
                                         ▼
                         ┌────────────────────────────────┐
                         │        CUSTOMER SERVICE        │
                         │────────────────────────────────│
                         │ 7. Validates same JWT again    │
                         │    (resource server)           │
                         │                                │
                         │ 8. Checks roles + permissions  │
                         │                                │
                         │ 9. Returns customer data       │
                         └────────────────────────────────┘

        1. User sends JWT → Order Service
        2. Order Service validates JWT using SecurityConfig
        3. JwtAuthConverter + KeycloakRoleConverter extract roles
        4. Order Service needs customer data → FeignClient call
        5. RequestInterceptor forwards the same JWT
        6. Customer Service validates JWT
        7. Customer Service returns the response
        8. Order Service uses the data to complete order logic

How to Run :
    1. Start Keycloak
    2. Start Customer Service
    3. Start Order Service
    4. Call API using a valid JWT access token