package com.xxl.job.admin.dao;

import org.springframework.test.context.ActiveProfiles;
import wo1261931870.testxxljob.TestXxlJobApplication;
import wo1261931870.testxxljob.core.model.XxlJobRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import wo1261931870.testxxljob.dao.XxlJobRegistryDao;

import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@SpringBootTest(classes = TestXxlJobApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class XxlJobRegistryDaoTest {

    @Resource
    private XxlJobRegistryDao xxlJobRegistryDao;

    @Test
    public void test(){
        int ret = xxlJobRegistryDao.registryUpdate("g1", "k1", "v1", new Date());
        if (ret < 1) {
            ret = xxlJobRegistryDao.registrySave("g1", "k1", "v1", new Date());
        }

        Date validSince = new Date(System.currentTimeMillis() - 1000L);
        List<XxlJobRegistry> list = xxlJobRegistryDao.findAll(validSince);

        int ret2 = xxlJobRegistryDao.removeDead(Arrays.asList(1));
    }

}
