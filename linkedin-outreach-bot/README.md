# LinkedIn Outreach Bot

## Overview
This project is a Spring Boot application that:

- Searches LinkedIn profiles using Selenium WebDriver
- Extracts candidate information (Name, Title, Location, Company, LinkedIn URL)
- Scores candidates based on search criteria
- Generates personalized outreach messages
- Displays results in a dashboard
- Exports results to Excel

## Prerequisites

Install the following:

- Java 21 (JDK)
- Maven 3.9+
- Google Chrome
- IntelliJ IDEA (optional)
- Git

## Clone the Project

```bash
git clone <your-repository-url>
cd linkedin-outreach-bot
```

## Install Dependencies

```bash
mvn clean install
```

## Configure Chrome Profile

The application uses a persistent Chrome profile to avoid logging in repeatedly.

Example path:

```text
C:\selenium-profile
```

Update the ChromeOptions configuration if required.

## Run the Application

From IntelliJ:

- Open the project
- Load Maven dependencies
- Run LinkedinBotApplication.java

Or from terminal:

```bash
mvn spring-boot:run
```

## Open Dashboard

Browse to:

```text
http://localhost:8080/dashboard
```

## Using the Application

1. Enter a job title such as:
   - Java Developer
   - Python Developer
   - Reltio MDM Developer

2. Enter skills.
3. Click Generate Ranking.
4. Review ranked candidates.
5. Click Download Excel to export results.

## Project Flow

```text
LinkedIn Search
      ↓
Selenium Extraction
      ↓
Candidate Scoring
      ↓
Message Generation
      ↓
Dashboard
      ↓
Excel Export
```

## Output

The application generates:

```text
candidate_tracker.xlsx
```

containing candidate details, scores, messages, and LinkedIn profile links.

## Troubleshooting

### Chrome opens every search
Ensure the browser session is reused through LinkedInBrowserService.

### Login required again
Verify the Chrome user profile directory is configured and reused.

### No candidates returned
- Verify LinkedIn search results are visible.
- Check XPath selectors.
- Increase page wait time if necessary.

## Author

Asif
