import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;


import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class OpenLibraryTest {
    private WebDriver driver;
    private WebDriverWait wait;
    private final String baseUrl = "https://openlibrary.org";

    @BeforeEach
    void setUp() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        driver.get(baseUrl);
    }

    @Test
    @Order(1)
    @DisplayName("1. Проверка заголовка страницы")
    void testTitle() {
        wait.until(d -> d.getTitle() != null && !d.getTitle().isEmpty());
        assertTrue(driver.getTitle().contains("Open Library"));
    }

    @Test
    @Order(2)
    @DisplayName("2. Проверка видимости логотипа")
    void testLogoVisibility() {
        WebElement logo = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//header//a[@href='/']")));
        assertTrue(logo.isDisplayed());
    }

    @Test
    @Order(3)
    @DisplayName("3. Заполнение поля поиска")
    void testSearchInput() {
        WebElement searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("q")));
        searchInput.sendKeys("Java Programming");
        assertEquals("Java Programming", searchInput.getAttribute("value"));
    }

    @Test
    @Order(4)
    @DisplayName("4. Эмуляция нажатия на кнопку поиска")
    void testSearchButton() {
        WebElement searchInput = wait.until(ExpectedConditions.elementToBeClickable(By.name("q")));
        searchInput.sendKeys("Spring Boot");
        searchInput.sendKeys(Keys.ENTER);
        wait.until(ExpectedConditions.urlContains("q=Spring+Boot"));
        assertTrue(driver.getCurrentUrl().contains("q=Spring+Boot"));
    }

    @Test
    @Order(5)
    @DisplayName("5. Проверка появления результатов поиска")
    void testResultsVisible() {
        driver.get(baseUrl + "/search?q=Clean+Code");
        WebElement results = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//ul[contains(@class, 'list-of-results')] | //div[@id='searchResults']")));
        assertTrue(results.isDisplayed());
    }

    @Test
    @Order(6)
    @DisplayName("6. Переход по ссылке (клик на первую книгу)")
    void testBookLinkTransition() {
        driver.get(baseUrl + "/search?q=Clean+Code");
        // Ждем появления ссылок на книги и кликаем по первой
        WebElement firstBookLink = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//h3/a")));
        firstBookLink.click();
        assertTrue(driver.getCurrentUrl().contains("/books/"));
    }

    @Test
    @Order(7)
    @DisplayName("7. Очистка текстового поля")
    void testClearSearchField() {
        WebElement searchInput = wait.until(ExpectedConditions.elementToBeClickable(By.name("q")));
        searchInput.sendKeys("Temporary text");
        searchInput.clear();
        assertEquals("", searchInput.getAttribute("value"));
    }

    @Test
    @Order(8)
    @DisplayName("8. Видимость кнопки Log In")
    void testLoginButtonVisibility() {
        WebElement loginBtn = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//a[contains(@href, '/account/login')]")));
        assertTrue(loginBtn.isDisplayed());
    }

    @Test
    @Order(9)
    @DisplayName("9. Проверка ссылки Donate")
    void testDonateLink() {
        WebElement donateLink = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//a[contains(@href, 'donate')]")));
        assertTrue(donateLink.isDisplayed());
    }

    @Test
    @Order(10)
    @DisplayName("10. Проверка видимости футера")
    void testFooterVisibility() {
        WebElement footer = wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("footer")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", footer);
        assertTrue(footer.isDisplayed());
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}