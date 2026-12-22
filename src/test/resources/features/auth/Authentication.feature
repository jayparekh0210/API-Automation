Feature: API Authentication and Token Chaining

  # Test 1: Authentication PASS (valid JWT + JSON schema + SLA)
  @Smoke @Auth @Positive
  Scenario Outline: Successful login returns access and refresh tokens
    When user sends login request with username "<username>" and password "<password>"
    Then API response status code should be 200
    And response time should be within configured SLA
    And login response should contain valid tokens and match schema

    Examples:
      | username | password   |
      | emilys   | emilyspass |

  # Test 2: Authentication FAIL (invalid password)
  @Regression @Auth @Negative
  Scenario Outline: Login fails with invalid credentials
    When user sends login request with username "<username>" and password "<password>"
    Then API response status code should be 400
    And error response message should contain "Invalid credentials" and contain no token

    Examples:
      | username | password      |
      | emilys   | wrongPass123! |

  # Test 3: Authentication FAIL (missing required password field)
  @Regression @Auth @Negative
  Scenario: Login fails when password is missing from payload
    When user sends login request with username "emilys" and missing password
    Then API response status code should be 400
    And error response message should contain "required" and contain no token

  # Test 4: Chained API PASS (Get Bearer Token -> Call Protected /auth/me)
  @Smoke @Chained @Positive
  Scenario: Fetch authenticated user profile using chained Bearer token
    Given user has authenticated successfully with username "emilys" and password "emilyspass"
    When user calls protected profile endpoint with stored access token
    Then API response status code should be 200
    And response time should be within configured SLA
    And user profile response should match authenticated user and schema

  # Test 5: Chained API FAIL (Tampered / Expired Bearer Token)
  @Regression @Chained @Negative
  Scenario: Protected profile endpoint rejects invalid Bearer token
    When user calls protected profile endpoint with bearer token "eyJhbGciOiJIUzI1NiJ9.invalid.signature"
    Then API response status code should be 401
    And error response message should contain "Invalid/Expired Token" and contain no token

  # Test 6: Chained API FAIL (Missing Authorization Header)
  @Regression @Chained @Negative
  Scenario: Protected profile endpoint rejects request without Authorization header
    When user calls protected profile endpoint without authorization header
    Then API response status code should be 401
    And error response message should contain "required" and contain no token