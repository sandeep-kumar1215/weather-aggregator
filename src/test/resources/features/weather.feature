Feature: Fetching and querying weather readings

  As a client of the weather aggregator
  I want to fetch current weather for a city and query stored readings
  So that I can see up-to-date and historical weather information

  Scenario: Fetching weather for a known city stores and returns a reading
    Given Open-Meteo resolves "Timisoara" to latitude 45.75 and longitude 21.23
    And Open-Meteo reports current weather of 22.4 C, wind 14.2 kmh, code 3 for that location
    When I fetch the weather for "Timisoara"
    Then the response status is 200
    And the response body has city "Timisoara" and weather description "Overcast"

  Scenario: Fetching weather for an unknown city fails with not found
    Given Open-Meteo has no match for "Nowhereville"
    When I fetch the weather for "Nowhereville"
    Then the response status is 404

  Scenario: Fetching weather when the provider is unavailable fails with a gateway error
    Given Open-Meteo resolves "Berlin" to latitude 52.52 and longitude 13.41
    And Open-Meteo's forecast endpoint is unavailable for that location
    When I fetch the weather for "Berlin"
    Then the response status is 502

  Scenario: Listing stored readings returns them most recent first
    Given Open-Meteo resolves "Paris" to latitude 48.85 and longitude 2.35
    And Open-Meteo reports current weather of 10.0 C, wind 5.0 kmh, code 1 for that location
    And I have already fetched the weather for "Paris"
    And Open-Meteo reports current weather of 15.0 C, wind 8.0 kmh, code 0 for that location
    And I have already fetched the weather for "Paris"
    When I list the stored readings for "Paris"
    Then the response status is 200
    And the most recent reading listed has weather description "Clear sky"

  Scenario: The latest reading is found by the name the user typed
    Given Open-Meteo resolves "iasi" as "Iași" at latitude 47.16 and longitude 27.58
    And Open-Meteo reports current weather of 9.0 C, wind 4.0 kmh, code 61 for that location
    And I have already fetched the weather for "iasi"
    When I request the latest reading for "Iasi"
    Then the response status is 200
    And the response body has city "Iași" and weather description "Rain: slight"
