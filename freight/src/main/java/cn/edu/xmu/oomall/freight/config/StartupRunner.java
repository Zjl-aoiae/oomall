//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.freight.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupRunner implements ApplicationRunner {

    private final Logger logger = LoggerFactory.getLogger(StartupRunner.class);

    /**
     * Description: 启动时运行的方法
     * @author Ming Qiu
     * <p>
     * date: 2022-11-01 1:33
     * @param args
     * @throws Exception
     */
    @Override
    public void run(ApplicationArguments args) throws Exception {
        logger.info("freight StartupRunner initialized.");
    }
}
