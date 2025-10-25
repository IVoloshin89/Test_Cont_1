package ru.netology.springBootDemo;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.GenericContainer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SpringBootDemoApplicationTests {
    @Autowired
    TestRestTemplate restTemplate;

    private static final GenericContainer<?> myapp1 = new GenericContainer<>("devapp")
            .withExposedPorts(8080);
    private static final GenericContainer<?> myapp2 = new GenericContainer<>("prodapp")
            .withExposedPorts(8081);


    @BeforeAll
    public static void setUp() {
        myapp1.start();
        myapp2.start();

    }

    @Test
    void contextLoads() {
        ResponseEntity<String> forEntity1 = restTemplate.getForEntity("http://localhost:" + myapp1.getMappedPort(8080) + "/profile", String.class);
        String profile1 = forEntity1.getBody();
        assertEquals(profile1.substring(profile1.lastIndexOf(" ") + 1), "dev");

        ResponseEntity<String> forEntity2 = restTemplate.getForEntity("http://localhost:" + myapp2.getMappedPort(8081) + "/profile", String.class);
        String profile2 = forEntity2.getBody();
        assertEquals(profile2.substring(profile2.lastIndexOf(" ") + 1), "production");

        //Получение портов
        Integer devPort = myapp1.getMappedPort(8080);
        System.out.println("devPort = " + devPort);
        Integer prodPort = myapp2.getMappedPort(8081);
        System.out.println("prodPort = " + prodPort);
    }

    @Test
    public void testDevHealth() {
        // Получаем маппинг порта для dev контейнера
        Integer devPort = myapp1.getMappedPort(8080);
        String devUrl = "http://localhost:" + devPort + "/actuator/health";
        System.out.println("devURL = " + devUrl);

        ResponseEntity<String> responseDev = restTemplate.getForEntity(devUrl, String.class);
        System.out.println("respDev= " + responseDev);
        assertEquals(HttpStatus.OK, responseDev.getStatusCode());
        assertTrue(responseDev.getBody().contains("UP"));
    }

    @Test
    public void testProdHealth() {
        // Получаем маппинг порта для prod контейнера
        Integer prodPort = myapp2.getMappedPort(8081);
        String prodUrl = "http://localhost:" + prodPort + "/actuator/health";
        System.out.println("devURL = " + prodUrl);

        ResponseEntity<String> responseProd = restTemplate.getForEntity(prodUrl, String.class);
        System.out.println("respDev= " + responseProd);
        assertEquals(HttpStatus.OK, responseProd.getStatusCode());
        assertTrue(responseProd.getBody().contains("UP"));
    }
}
