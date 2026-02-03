package cn.edu.xmu.oomall.logistics.controller;

import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.oomall.logistics.LogisticsApplication;
import cn.edu.xmu.oomall.logistics.dao.bo.Region;
import cn.edu.xmu.oomall.logistics.dao.logistics.JTAdaptor;
import cn.edu.xmu.oomall.logistics.dao.logistics.SFAdaptor;
import cn.edu.xmu.oomall.logistics.dao.logistics.ZTOAdaptor;
import cn.edu.xmu.oomall.logistics.dao.logistics.retObj.PostCreatePackageAdaptorDto;
import cn.edu.xmu.oomall.logistics.dao.openfeign.RegionDao;
import cn.edu.xmu.oomall.logistics.model.LogisticsReturnNo;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.hamcrest.CoreMatchers.is;

@SpringBootTest(classes = LogisticsApplication.class)
@AutoConfigureMockMvc
@Transactional(propagation = Propagation.REQUIRED)
public class ExpressControllerTest {
        @Autowired
        private MockMvc mockMvc;
        @MockitoBean
        private RedisUtil redisUtil;
        @MockitoBean
        private ZTOAdaptor ztoAdaptor;
        @MockitoBean
        private SFAdaptor sfAdaptor;
        @MockitoBean
        private JTAdaptor jtAdaptor;
        @MockitoBean
        private RegionDao regionDao;

        private static String adminToken;
        private static String shop1Token;
        private static String shop2Token;
        private final String CREATE_PACKAGE = "/internal/shops/{shopId}/packages";
        private final String CANCEL_PACKAGE = "/internal/shops/{shopId}/packages/{id}/cancel";
        private final String SEND_PACKAGE = "/internal/shops/{shopId}/packages/{id}/send";

        @BeforeEach
        void initMocks() {
                // 模拟仓库所在地区 (对应手工插入数据库的 Warehouse region_id=1)
                Region warehouseRegion = new Region();
                warehouseRegion.setId(1L);
                warehouseRegion.setName("厦门思明仓储中心");

                // 模拟客户所在地区 (对应测试用例 JSON 中的 regionId=6)
                Region customerRegion = new Region();
                customerRegion.setId(6L);
                customerRegion.setName("翻斗花园住宅区");

                // 默认行为
                Mockito.when(regionDao.findById(Mockito.anyLong())).thenReturn(warehouseRegion);
                // 特殊匹配
                Mockito.when(regionDao.findById(6L)).thenReturn(customerRegion);
                Mockito.when(regionDao.findById(1L)).thenReturn(warehouseRegion);
        }

        @BeforeAll
        static void setUp() {
                Instant expire = Instant.now().plus(3600, ChronoUnit.SECONDS);
                UserToken adminUser = UserToken.builder().id(1L).name("13088admin").departId(0L).userLevel(1)
                                .expireTime(expire)
                                .build();
                adminToken = JacksonUtil.toJson(adminUser);

                UserToken shop1User = UserToken.builder().id(1L).name("shop1").departId(16L).userLevel(1)
                                .expireTime(expire)
                                .build();
                shop1Token = JacksonUtil.toJson(shop1User);

                UserToken shop2User = UserToken.builder().id(1L).name("shop2").departId(2L).userLevel(1)
                                .expireTime(expire)
                                .build();
                shop2Token = JacksonUtil.toJson(shop2User);

        }

        /**
         * 创建成功，快乐路径
         */
        @Test
        public void testCreatePackage() throws Exception {
                PostCreatePackageAdaptorDto postCreatePackageAdaptorDto = new PostCreatePackageAdaptorDto(1, "202311");
                Mockito.when(ztoAdaptor.createPackage(Mockito.any(), Mockito.any()))
                                .thenReturn(postCreatePackageAdaptorDto);
                Mockito.when(jtAdaptor.createPackage(Mockito.any(), Mockito.any()))
                                .thenReturn(postCreatePackageAdaptorDto);
                Mockito.when(sfAdaptor.createPackage(Mockito.any(), Mockito.any()))
                                .thenReturn(postCreatePackageAdaptorDto);

                // 新的 JSON 结构: address + contractId + cargoDetails
                // PayMethod=1 (Sender Pays)，address 代表 Receiver
                String body = "{\"contractId\": 31, \"payMethod\": 1, \"address\": {\"name\": \"张三\",\"mobile\": \"4321\",\"regionId\": 6, \"address\": \"翻斗大街\"}, \"cargoDetails\": [{\"id\": 101, \"name\": \"Book\", \"weight\": 500}]}";

                this.mockMvc.perform(MockMvcRequestBuilders.post(CREATE_PACKAGE, 16)
                                .header("authorization", adminToken)
                                .contentType(MediaType.APPLICATION_JSON_VALUE)
                                .content(body))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.errNo").value(ReturnNo.CREATED.getErrNo()));
        }

        /**
         * 通知揽件成功
         */
        @Test
        public void testSendPackage() throws Exception {
                // 访问真实数据库时存在脏数据，只好在这里重新创建包裹
                PostCreatePackageAdaptorDto postCreatePackageAdaptorDto = new PostCreatePackageAdaptorDto(1, "202311");
                Mockito.when(ztoAdaptor.createPackage(Mockito.any(), Mockito.any()))
                                .thenReturn(postCreatePackageAdaptorDto);
                Mockito.when(jtAdaptor.createPackage(Mockito.any(), Mockito.any()))
                                .thenReturn(postCreatePackageAdaptorDto);
                Mockito.when(sfAdaptor.createPackage(Mockito.any(), Mockito.any()))
                                .thenReturn(postCreatePackageAdaptorDto);

                String createBody = "{\"contractId\": 31, \"payMethod\": 1, \"address\": {\"name\": \"张三\",\"mobile\": \"4321\",\"regionId\": 6, \"address\": \"翻斗大街\"}, \"cargoDetails\": [{\"id\": 101, \"name\": \"Book\", \"weight\": 500}]}";

                String responseString = this.mockMvc.perform(MockMvcRequestBuilders.post(CREATE_PACKAGE, 16)
                                .header("authorization", adminToken)
                                .contentType(MediaType.APPLICATION_JSON_VALUE)
                                .content(createBody))
                                .andExpect(status().isCreated())
                                .andReturn().getResponse().getContentAsString();

                JsonNode responseJson = JacksonUtil.toObj(responseString, JsonNode.class);
                Long id = responseJson.get("data").get("id").asLong();

                String json = "{\"startTime\":\"2023-12-20T00:00:00\",\"endTime\":\"2023-12-25T00:00:00\"}";
                this.mockMvc.perform(MockMvcRequestBuilders.put(SEND_PACKAGE, 16, id)
                                .header("authorization", shop1Token)
                                .contentType(MediaType.APPLICATION_JSON_VALUE).content(json))
                                .andExpect(status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
        }

        /**
         * 通知揽件失败，不是自己店铺的
         */
        @Test
        public void testSendPackageGivenWrongUser() throws Exception {
                String json = "{\"startTime\":\"2023-12-20T00:00:00\",\"endTime\":\"2023-12-25T00:00:00\"}";
                this.mockMvc.perform(MockMvcRequestBuilders.put(SEND_PACKAGE, 2, 7)
                                .header("authorization", shop2Token)
                                .contentType(MediaType.APPLICATION_JSON_VALUE).content(json))
                                .andExpect(status().isForbidden())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo",
                                                is(ReturnNo.RESOURCE_ID_OUTSCOPE.getErrNo())));
        }

        /**
         * 通知揽件失败，状态不对
         */
        @Test
        public void testSendPackageGivenWrongStatue() throws Exception {
                String json = "{\"startTime\":\"2023-12-20T00:00:00\",\"endTime\":\"2023-12-25T00:00:00\"}";
                this.mockMvc.perform(MockMvcRequestBuilders.put(SEND_PACKAGE, 16, 8)
                                .header("authorization", shop1Token)
                                .contentType(MediaType.APPLICATION_JSON_VALUE).content(json))
                                .andExpect(status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo",
                                                is(LogisticsReturnNo.Express_Status_Not_Allowed.getErrNo())));
        }

        /**
         * 取消运单
         */
        @Test
        public void testCancelPackage() throws Exception {
                // 访问真实数据库时存在脏数据，只好在这里重新创建包裹
                PostCreatePackageAdaptorDto postCreatePackageAdaptorDto = new PostCreatePackageAdaptorDto(1, "202311");
                Mockito.when(ztoAdaptor.createPackage(Mockito.any(), Mockito.any()))
                                .thenReturn(postCreatePackageAdaptorDto);
                Mockito.when(jtAdaptor.createPackage(Mockito.any(), Mockito.any()))
                                .thenReturn(postCreatePackageAdaptorDto);
                Mockito.when(sfAdaptor.createPackage(Mockito.any(), Mockito.any()))
                                .thenReturn(postCreatePackageAdaptorDto);

                String createBody = "{\"contractId\": 31, \"payMethod\": 1, \"address\": {\"name\": \"张三\",\"mobile\": \"4321\",\"regionId\": 6, \"address\": \"翻斗大街\"}, \"cargoDetails\": [{\"id\": 101, \"name\": \"Book\", \"weight\": 500}]}";

                String responseString = this.mockMvc.perform(MockMvcRequestBuilders.post(CREATE_PACKAGE, 16)
                                .header("authorization", adminToken)
                                .contentType(MediaType.APPLICATION_JSON_VALUE)
                                .content(createBody))
                                .andExpect(status().isCreated())
                                .andReturn().getResponse().getContentAsString();

                JsonNode responseJson = JacksonUtil.toObj(responseString, JsonNode.class);
                Long id = responseJson.get("data").get("id").asLong();

                this.mockMvc.perform(MockMvcRequestBuilders.put(CANCEL_PACKAGE, 16, id)
                                .header("authorization", shop1Token)
                                .contentType(MediaType.APPLICATION_JSON_VALUE))
                                .andExpect(status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
        }

        /**
         * 取消运单
         * 状态不对
         */
        @Test
        public void testCancelPackageGiveWrongStatue() throws Exception {
                this.mockMvc.perform(MockMvcRequestBuilders.put(CANCEL_PACKAGE, 16, 8)
                                .header("authorization", shop1Token)
                                .contentType(MediaType.APPLICATION_JSON_VALUE))
                                .andExpect(status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo",
                                                is(LogisticsReturnNo.Express_Status_Not_Allowed.getErrNo())));
        }
}