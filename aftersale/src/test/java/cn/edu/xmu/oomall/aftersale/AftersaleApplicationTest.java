package cn.edu.xmu.oomall.aftersale;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class AftersaleApplicationTest {

    @Test
    public void testMainClassHasSpringBootApplication() {
        assertTrue(AftersaleApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }
}
