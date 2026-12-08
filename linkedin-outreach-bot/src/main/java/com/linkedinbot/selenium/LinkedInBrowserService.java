package com.linkedinbot.selenium;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class LinkedInBrowserService {

    private static WebDriver driver;

    public WebDriver getDriver() {

        return driver;
    }

    public void startBrowser() {

        if (isAlive()) {
            return;
        }

        driver = null;

        WebDriverManager.chromedriver().setup();

        ChromeOptions options =
                new ChromeOptions();

        options.addArguments(
                "--user-data-dir=C:\\selenium-profile"
        );

        driver =
                new ChromeDriver(options);

        driver.manage()
                .window()
                .maximize();
    }

    public void openLinkedIn() {

        driver.get(
                "https://www.linkedin.com"
        );
    }

    public void closeBrowser() {

        if(driver != null) {

            driver.quit();
        }
    }

    public void openSearch(
            String keywords) {

        driver.get(
                "https://www.linkedin.com/search/results/people/?keywords="
                        + keywords.replace(" ", "%20")
        );
    }

    public void loginManually() {

        driver.get(
                "https://www.linkedin.com"
        );

        if (driver.getCurrentUrl()
                .contains("login")) {

            System.out.println(
                    "Please login manually."
            );

            System.out.println(
                    "Press ENTER after login..."
            );

            try {

                System.in.read();

            } catch (Exception e) {

                e.printStackTrace();
            }
        }
    }

    public void printTitle() {

        System.out.println(
                driver.getTitle()
        );
    }

    public boolean isAlive() {

        try {

            if (driver == null) {
                return false;
            }

            driver.getTitle();

            return true;

        } catch (Exception e) {

            driver = null;

            return false;
        }
    }
}