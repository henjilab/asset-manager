package br.com.henjilab.assetmanager;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class AssetManagerApplicationTests {

    @Test
    void contextLoads() {
    }

}
