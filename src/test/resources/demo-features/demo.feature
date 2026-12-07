@demo
Feature: Self-contained local E2E framework verification

  Background:
    Given the user is at "demo home" page
    And the user has accepted the cookies

  Scenario: Cookie dismissal, CSS element count, and element invisibility
    Then the user cannot see element "cookie banner"
    And the user sees "framework_auto Local Demo" at "demo heading"
    And the user sees 3 elements matching "demo feature items"
    And the user can see element "secret notice"
    When the user clicks "toggle notice btn" button
    Then the user cannot see element "secret notice"

  Scenario: Contact form input, clear, dropdown select, value, class, and scenario memory
    When the user clicks on element "demo nav contact"
    And the user waits for page to load
    Then the user is located on the page "demo contact"
    And element "demo name" should have value "Initial Name"
    When the user clears and types "Ada Lovelace" into "demo name"
    And the user types "ada@example.org" into "demo email"
    And the user selects "Support" in "demo topic"
    And the user clicks "demo submit" button
    Then the user can see element "demo result"
    And element "demo result" should have class containing "submitted"
    And the user sees "Thank you, Ada Lovelace (ada@example.org) - Support" at "demo result"
    When the user remembers text of "demo result" as "confirmation_msg"
    Then the user sees remembered "confirmation_msg" at "demo result"

  Scenario: Switch into embedded iframe and back to default content
    When the user switches to iframe "demo iframe"
    Then the user sees "Inside Embedded Frame" at "iframe heading"
    When the user switches to default content
    Then the user sees "framework_auto Local Demo" at "demo heading"

  Scenario: Open link in a new window and switch focus
    When the user clicks on element "demo popup link"
    And the user switches to the new window
    And the user waits for page to load
    Then the user is located on the page "demo popup"
    And the user sees "Popup Window Loaded" at "popup title"

  Scenario: Accept browser alert dialog and verify attribute
    Then element "demo nav contact" should have attribute "href" with value "/contact.html"
    When the user clicks "demo alert btn" button
    And the user accepts the alert
    Then the user sees "Alert accepted" at "alert status"
