//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.PageDto;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.aftersale.AftersaleTestApplication;
import cn.edu.xmu.oomall.aftersale.controller.dto.ConfirmAftersaleDto;
import cn.edu.xmu.oomall.aftersale.controller.dto.ConsigneeDto;
import cn.edu.xmu.oomall.aftersale.controller.dto.CreateAftersaleDto;
import cn.edu.xmu.oomall.aftersale.controller.dto.ModifyAftersaleDto;
import cn.edu.xmu.oomall.aftersale.controller.dto.ReceiveAftersaleDto;
import cn.edu.xmu.oomall.aftersale.dao.AftersaleDao;
import cn.edu.xmu.oomall.aftersale.dao.HistoryDao;
import cn.edu.xmu.oomall.aftersale.dao.bo.Aftersale;
import cn.edu.xmu.oomall.aftersale.dao.bo.History;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 售后单服务测试类
 * 使用真实的 DAO 和 H2 数据库，确保代码覆盖率统计准确
 */
@SpringBootTest(classes = AftersaleTestApplication.class)
@ActiveProfiles("test")
@Transactional(propagation = Propagation.REQUIRES_NEW)
@Rollback
public class AftersaleServiceTest {

    @Autowired
    private AftersaleService aftersaleService;

    @Autowired
    private AftersaleDao aftersaleDao;

    @Autowired
    private HistoryDao historyDao;

    private UserToken userToken;

    @BeforeEach
    void setUp() {
        userToken = UserToken.builder()
                .id(1L)
                .name("testUser")
                .departId(1L)
                .userLevel(1)
                .build();
    }

    @Test
    void testGetStates() {
        // 测试获取所有状态
        List<cn.edu.xmu.oomall.aftersale.controller.vo.StateVo> states = aftersaleService.getStates();
        assertNotNull(states);
        assertFalse(states.isEmpty());
        // 验证状态数量
        assertEquals(8, states.size());
    }

    @Test
    void testCreateAftersale() {
        // 准备测试数据
        Long orderItemId = 100L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(2L);
        dto.setReason("商品质量问题");

        ConsigneeDto consigneeDto = new ConsigneeDto();
        consigneeDto.setRegionId(1001L);
        consigneeDto.setAddress("测试地址");
        consigneeDto.setName("张三");
        consigneeDto.setMobile("13800138000");
        dto.setConsignee(consigneeDto);

        // 执行测试（使用真实的 DAO）
        Aftersale result = aftersaleService.createAftersale(orderItemId, dto, userToken);

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getId());
        assertNotNull(result.getAftersaleSn());
        assertEquals(orderItemId, result.getOrderItemId());
        assertEquals(userToken.getId(), result.getCustomerId());
        assertEquals(Aftersale.TYPE_RETURN, result.getType());
        assertEquals(2L, result.getQuantity());
        assertEquals("商品质量问题", result.getReason());
        assertEquals(Aftersale.STATUS_NEW, result.getStatus());
        assertEquals(1001L, result.getRegionId());
        assertEquals("测试地址", result.getAddress());
        assertEquals("张三", result.getConsignee());
        assertEquals("13800138000", result.getMobile());

        // 验证历史记录已创建
        List<History> histories = historyDao.retrieveByAftersaleId(result.getId(), 1, 10);
        assertEquals(1, histories.size());
        assertEquals("顾客提交售后单", histories.get(0).getContent());
    }

    @Test
    void testCreateAftersaleWithoutConsignee() {
        // 测试不包含收货信息的售后单
        Long orderItemId = 101L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_REFUND);
        dto.setQuantity(1L);
        dto.setReason("不想要了");
        dto.setConsignee(null);

        Aftersale result = aftersaleService.createAftersale(orderItemId, dto, userToken);

        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals(Aftersale.TYPE_REFUND, result.getType());
        assertEquals(1L, result.getQuantity());
        assertEquals("不想要了", result.getReason());
        assertEquals(Aftersale.STATUS_NEW, result.getStatus());
    }

    @Test
    void testQueryAllReturnOrder() {
        // 测试查询可申请售后的订单明细
        PageDto<Object> result = aftersaleService.queryAllReturnOrder(1, 10, userToken);
        assertNotNull(result);
        assertEquals(1, result.getPage());
        assertEquals(10, result.getPageSize());
    }

    @Test
    void testGetAftersales() {
        // 先创建一个售后单
        Long orderItemId = 102L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试查询");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto, userToken);

        // 执行测试
        PageDto<Aftersale> result = aftersaleService.getAftersales(1, 10, null, null, userToken);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getPage());
        assertEquals(10, result.getPageSize());
        assertTrue(result.getList().size() >= 1);
        // 验证创建的售后单在列表中
        boolean found = result.getList().stream()
                .anyMatch(a -> a.getId().equals(created.getId()));
        assertTrue(found);
    }

    @Test
    void testGetAftersaleById() {
        // 先创建一个售后单
        Long orderItemId = 103L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试查询详情");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto, userToken);

        // 执行测试
        Aftersale result = aftersaleService.getAftersaleById(created.getId(), userToken);

        // 验证结果
        assertNotNull(result);
        assertEquals(created.getId(), result.getId());
        assertEquals(created.getAftersaleSn(), result.getAftersaleSn());
        assertEquals(userToken.getId(), result.getCustomerId());
        assertEquals(Aftersale.STATUS_NEW, result.getStatus());
    }

    @Test
    void testModifyAftersale() {
        // 先创建一个售后单
        Long orderItemId = 104L;
        CreateAftersaleDto createDto = new CreateAftersaleDto();
        createDto.setType(Aftersale.TYPE_RETURN);
        createDto.setQuantity(1L);
        createDto.setReason("原原因");
        Aftersale created = aftersaleService.createAftersale(orderItemId, createDto, userToken);

        ModifyAftersaleDto dto = new ModifyAftersaleDto();
        dto.setReason("新原因");

        // 执行测试
        aftersaleService.modifyAftersale(created.getId(), dto, userToken);

        // 验证结果
        Aftersale updated = aftersaleService.getAftersaleById(created.getId(), userToken);
        assertEquals("新原因", updated.getReason());
        
        // 验证历史记录
        List<History> histories = historyDao.retrieveByAftersaleId(created.getId(), 1, 10);
        assertEquals(2, histories.size()); // 创建 + 修改
        boolean found = histories.stream()
                .anyMatch(h -> h.getContent().equals("顾客修改售后单信息"));
        assertTrue(found);
    }

    @Test
    void testModifyAftersaleWithInvalidStatus() {
        // 先创建一个售后单并修改状态为处理中
        Long orderItemId = 105L;
        CreateAftersaleDto createDto = new CreateAftersaleDto();
        createDto.setType(Aftersale.TYPE_RETURN);
        createDto.setQuantity(1L);
        createDto.setReason("原原因");
        Aftersale created = aftersaleService.createAftersale(orderItemId, createDto, userToken);
        
        // 修改状态为处理中（通过直接操作 DAO）
        created.setStatus(Aftersale.STATUS_PROCESSING);
        aftersaleDao.save(created, userToken);

        ModifyAftersaleDto dto = new ModifyAftersaleDto();
        dto.setReason("新原因");

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            aftersaleService.modifyAftersale(created.getId(), dto, userToken);
        });

        assertEquals(ReturnNo.STATENOTALLOW, exception.getErrno());
    }

    @Test
    void testModifyAftersaleWithConsignee() {
        // 先创建一个售后单
        Long orderItemId = 106L;
        CreateAftersaleDto createDto = new CreateAftersaleDto();
        createDto.setType(Aftersale.TYPE_RETURN);
        createDto.setQuantity(1L);
        createDto.setReason("原原因");
        Aftersale created = aftersaleService.createAftersale(orderItemId, createDto, userToken);

        ModifyAftersaleDto dto = new ModifyAftersaleDto();
        ConsigneeDto consigneeDto = new ConsigneeDto();
        consigneeDto.setRegionId(2001L);
        consigneeDto.setAddress("新地址");
        consigneeDto.setName("李四");
        consigneeDto.setMobile("13900139000");
        dto.setConsignee(consigneeDto);

        aftersaleService.modifyAftersale(created.getId(), dto, userToken);

        // 验证收货信息已更新
        Aftersale updated = aftersaleService.getAftersaleById(created.getId(), userToken);
        assertEquals(2001L, updated.getRegionId());
        assertEquals("新地址", updated.getAddress());
        assertEquals("李四", updated.getConsignee());
        assertEquals("13900139000", updated.getMobile());
    }

    @Test
    void testCancelAftersale() {
        // 先创建一个售后单
        Long orderItemId = 107L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试取消");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto, userToken);

        // 执行测试
        aftersaleService.cancelAftersale(created.getId(), userToken);

        // 验证结果
        Aftersale cancelled = aftersaleService.getAftersaleById(created.getId(), userToken);
        assertEquals(Aftersale.STATUS_CANCELLED, cancelled.getStatus());
        
        // 验证历史记录
        List<History> histories = historyDao.retrieveByAftersaleId(created.getId(), 1, 10);
        boolean found = histories.stream()
                .anyMatch(h -> h.getContent().equals("顾客取消售后单"));
        assertTrue(found);
    }

    @Test
    void testGetAllAftersales() {
        // 先创建一个售后单（需要设置 shopId）
        Long orderItemId = 108L;
        Long shopId = 1L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试商户查询");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto, userToken);
        // 设置 shopId（实际应该从订单模块获取，这里为了测试手动设置）
        created.setShopId(shopId);
        aftersaleDao.save(created, userToken);

        // 执行测试
        PageDto<Aftersale> result = aftersaleService.getAllAftersales(shopId, null, null, null, null, 1, 10, userToken);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getPage());
        assertEquals(10, result.getPageSize());
        assertTrue(result.getList().size() >= 1);
    }

    @Test
    void testGetAllAftersalesWithTimeRange() {
        // 先创建一个售后单
        Long orderItemId = 109L;
        Long shopId = 1L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试时间范围查询");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto, userToken);
        created.setShopId(shopId);
        aftersaleDao.save(created, userToken);

        // 测试带时间范围的查询
        String beginTimeStr = "2024-01-01 00:00:00";
        String endTimeStr = "2024-12-31 23:59:59";

        PageDto<Aftersale> result = aftersaleService.getAllAftersales(shopId, null, null, beginTimeStr, endTimeStr, 1, 10, userToken);

        assertNotNull(result);
        assertEquals(1, result.getPage());
        assertEquals(10, result.getPageSize());
    }

    @Test
    void testGetAftersaleByIdForShop() {
        // 先创建一个售后单
        Long orderItemId = 110L;
        Long shopId = 1L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试商户查询详情");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto, userToken);
        created.setShopId(shopId);
        aftersaleDao.save(created, userToken);

        // 执行测试
        Aftersale result = aftersaleService.getAftersaleByIdForShop(shopId, created.getId(), userToken);

        // 验证结果
        assertNotNull(result);
        assertEquals(created.getId(), result.getId());
        assertEquals(shopId, result.getShopId());
    }

    @Test
    void testCancelAftersaleByShop() {
        // 先创建一个售后单
        Long orderItemId = 111L;
        Long shopId = 1L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试商户取消");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto, userToken);
        created.setShopId(shopId);
        aftersaleDao.save(created, userToken);

        // 执行测试
        aftersaleService.cancelAftersaleByShop(shopId, created.getId(), userToken);

        // 验证结果
        Aftersale cancelled = aftersaleService.getAftersaleByIdForShop(shopId, created.getId(), userToken);
        assertEquals(Aftersale.STATUS_CANCELLED, cancelled.getStatus());
        
        // 验证历史记录
        List<History> histories = historyDao.retrieveByAftersaleId(created.getId(), 1, 10);
        boolean found = histories.stream()
                .anyMatch(h -> h.getContent().equals("商家取消售后单"));
        assertTrue(found);
    }

    @Test
    void testConfirmAftersale() {
        // 先创建一个售后单
        Long orderItemId = 112L;
        Long shopId = 1L;
        CreateAftersaleDto createDto = new CreateAftersaleDto();
        createDto.setType(Aftersale.TYPE_RETURN);
        createDto.setQuantity(1L);
        createDto.setReason("测试商户审核");
        Aftersale created = aftersaleService.createAftersale(orderItemId, createDto, userToken);
        created.setShopId(shopId);
        aftersaleDao.save(created, userToken);

        ConfirmAftersaleDto dto = new ConfirmAftersaleDto();
        dto.setConfirm(true);
        dto.setConclusion("同意售后");
        dto.setType(Aftersale.TYPE_RETURN);

        // 执行测试
        aftersaleService.confirmAftersale(shopId, created.getId(), dto, userToken);

        // 验证结果（退货类型确认后状态应该是 STATUS_WAIT_SEND_BACK）
        Aftersale confirmed = aftersaleService.getAftersaleByIdForShop(shopId, created.getId(), userToken);
        assertEquals(Aftersale.STATUS_WAIT_SEND_BACK, confirmed.getStatus());
        
        // 验证历史记录
        List<History> histories = historyDao.retrieveByAftersaleId(created.getId(), 1, 10);
        boolean found = histories.stream()
                .anyMatch(h -> h.getContent().equals("商户同意售后单"));
        assertTrue(found);
    }

    @Test
    void testConfirmAftersaleReject() {
        // 先创建一个售后单
        Long orderItemId = 113L;
        Long shopId = 1L;
        CreateAftersaleDto createDto = new CreateAftersaleDto();
        createDto.setType(Aftersale.TYPE_RETURN);
        createDto.setQuantity(1L);
        createDto.setReason("测试商户拒绝");
        Aftersale created = aftersaleService.createAftersale(orderItemId, createDto, userToken);
        created.setShopId(shopId);
        aftersaleDao.save(created, userToken);

        ConfirmAftersaleDto dto = new ConfirmAftersaleDto();
        dto.setConfirm(false);
        dto.setConclusion("不符合售后条件");

        aftersaleService.confirmAftersale(shopId, created.getId(), dto, userToken);

        // 验证历史记录
        List<History> histories = historyDao.retrieveByAftersaleId(created.getId(), 1, 10);
        boolean found = histories.stream()
                .anyMatch(h -> h.getContent().equals("商户拒绝售后单"));
        assertTrue(found);
        
        // 验证状态
        Aftersale rejected = aftersaleService.getAftersaleByIdForShop(shopId, created.getId(), userToken);
        assertEquals(Aftersale.STATUS_REJECTED, rejected.getStatus());
    }

    @Test
    void testReceiveAftersale() {
        // 先创建一个售后单并设置为待验收状态
        Long orderItemId = 114L;
        Long shopId = 1L;
        CreateAftersaleDto createDto = new CreateAftersaleDto();
        createDto.setType(Aftersale.TYPE_RETURN);
        createDto.setQuantity(1L);
        createDto.setReason("测试商户验收");
        Aftersale created = aftersaleService.createAftersale(orderItemId, createDto, userToken);
        created.setShopId(shopId);
        created.setStatus(Aftersale.STATUS_WAIT_RECEIVE);
        aftersaleDao.save(created, userToken);

        ReceiveAftersaleDto dto = new ReceiveAftersaleDto();
        dto.setConfirm(true);
        dto.setConclusion("验收通过");
        dto.setSerialNo("SN123456");

        // 执行测试
        aftersaleService.receiveAftersale(shopId, created.getId(), dto, userToken);

        // 验证结果
        Aftersale received = aftersaleService.getAftersaleByIdForShop(shopId, created.getId(), userToken);
        assertEquals(Aftersale.STATUS_FINISHED, received.getStatus());
        
        // 验证历史记录
        List<History> histories = historyDao.retrieveByAftersaleId(created.getId(), 1, 10);
        boolean found = histories.stream()
                .anyMatch(h -> h.getContent().equals("商户验收通过"));
        assertTrue(found);
    }

    @Test
    void testGetAllHistory() {
        // 先创建一个售后单（会自动创建历史记录）
        Long orderItemId = 116L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试历史记录");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto, userToken);

        // 执行测试
        PageDto<History> result = aftersaleService.getAllHistory(created.getId(), 1, 10, userToken);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getPage());
        assertEquals(10, result.getPageSize());
        assertTrue(result.getList().size() >= 1);
        // 验证历史记录内容
        boolean found = result.getList().stream()
                .anyMatch(h -> h.getContent().equals("顾客提交售后单"));
        assertTrue(found);
    }

    @Test
    void testGetAfterService() {
        // 先创建一个售后单
        Long orderItemId = 117L;
        Long shopId = 1L;
        Long serviceId = 100L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试服务单查询");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto, userToken);
        created.setShopId(shopId);
        created.setServiceId(serviceId);
        aftersaleDao.save(created, userToken);

        // 执行测试
        Object result = aftersaleService.getAfterService(shopId, created.getId(), userToken);

        // 验证结果
        assertNotNull(result);
        assertEquals(serviceId, result);
    }

    @Test
    void testGetAftersalesWithType() {
        // 创建不同类型的售后单
        Long orderItemId1 = 200L;
        CreateAftersaleDto dto1 = new CreateAftersaleDto();
        dto1.setType(Aftersale.TYPE_RETURN);
        dto1.setQuantity(1L);
        dto1.setReason("退货");
        aftersaleService.createAftersale(orderItemId1, dto1, userToken);

        Long orderItemId2 = 201L;
        CreateAftersaleDto dto2 = new CreateAftersaleDto();
        dto2.setType(Aftersale.TYPE_REFUND);
        dto2.setQuantity(1L);
        dto2.setReason("退款");
        aftersaleService.createAftersale(orderItemId2, dto2, userToken);

        // 测试按类型查询
        PageDto<Aftersale> result = aftersaleService.getAftersales(1, 10, null, Aftersale.TYPE_RETURN, userToken);
        assertNotNull(result);
        assertTrue(result.getList().stream().allMatch(a -> a.getType().equals(Aftersale.TYPE_RETURN)));
    }

    @Test
    void testGetAftersalesWithState() {
        // 创建售后单
        Long orderItemId = 202L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试状态查询");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto, userToken);

        // 测试按状态查询
        PageDto<Aftersale> result = aftersaleService.getAftersales(1, 10, Aftersale.STATUS_NEW, null, userToken);
        assertNotNull(result);
        assertTrue(result.getList().stream().anyMatch(a -> a.getId().equals(created.getId())));
    }

    @Test
    void testGetAftersalesWithTypeAndState() {
        // 创建售后单
        Long orderItemId = 203L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试类型和状态查询");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto, userToken);

        // 测试按类型和状态查询
        PageDto<Aftersale> result = aftersaleService.getAftersales(1, 10, Aftersale.STATUS_NEW, Aftersale.TYPE_RETURN, userToken);
        assertNotNull(result);
        assertTrue(result.getList().stream().anyMatch(a -> a.getId().equals(created.getId())));
    }

    @Test
    void testGetAllAftersalesWithType() {
        Long shopId = 1L;
        Long orderItemId = 204L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_EXCHANGE);
        dto.setQuantity(1L);
        dto.setReason("测试换货查询");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto, userToken);
        created.setShopId(shopId);
        aftersaleDao.save(created, userToken);

        PageDto<Aftersale> result = aftersaleService.getAllAftersales(shopId, Aftersale.TYPE_EXCHANGE, null, null, null, 1, 10, userToken);
        assertNotNull(result);
        assertTrue(result.getList().stream().anyMatch(a -> a.getId().equals(created.getId())));
    }

    @Test
    void testGetAllAftersalesWithState() {
        Long shopId = 1L;
        Long orderItemId = 205L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试状态查询");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto, userToken);
        created.setShopId(shopId);
        aftersaleDao.save(created, userToken);

        PageDto<Aftersale> result = aftersaleService.getAllAftersales(shopId, null, Aftersale.STATUS_NEW, null, null, 1, 10, userToken);
        assertNotNull(result);
        assertTrue(result.getList().stream().anyMatch(a -> a.getId().equals(created.getId())));
    }

    @Test
    void testGetAllAftersalesWithInvalidTimeFormat() {
        Long shopId = 1L;
        Long orderItemId = 206L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试时间格式错误");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto, userToken);
        created.setShopId(shopId);
        aftersaleDao.save(created, userToken);

        // 测试时间格式错误的情况（应该不会抛出异常，只是忽略时间参数）
        String invalidBeginTime = "invalid-time";
        String invalidEndTime = "invalid-time";
        PageDto<Aftersale> result = aftersaleService.getAllAftersales(shopId, null, null, invalidBeginTime, invalidEndTime, 1, 10, userToken);
        assertNotNull(result);
    }

    @Test
    void testConfirmAftersaleWithExchangeType() {
        Long shopId = 1L;
        Long orderItemId = 207L;
        CreateAftersaleDto createDto = new CreateAftersaleDto();
        createDto.setType(Aftersale.TYPE_RETURN);
        createDto.setQuantity(1L);
        createDto.setReason("测试换货审核");
        Aftersale created = aftersaleService.createAftersale(orderItemId, createDto, userToken);
        created.setShopId(shopId);
        aftersaleDao.save(created, userToken);

        ConfirmAftersaleDto dto = new ConfirmAftersaleDto();
        dto.setConfirm(true);
        dto.setConclusion("同意换货");
        dto.setType(Aftersale.TYPE_EXCHANGE); // 修改为换货

        aftersaleService.confirmAftersale(shopId, created.getId(), dto, userToken);

        Aftersale confirmed = aftersaleService.getAftersaleByIdForShop(shopId, created.getId(), userToken);
        assertEquals(Aftersale.TYPE_EXCHANGE, confirmed.getType());
        assertEquals(Aftersale.STATUS_WAIT_SEND_BACK, confirmed.getStatus());
    }

    @Test
    void testConfirmAftersaleWithRepairType() {
        Long shopId = 1L;
        Long orderItemId = 208L;
        CreateAftersaleDto createDto = new CreateAftersaleDto();
        createDto.setType(Aftersale.TYPE_REPAIR);
        createDto.setQuantity(1L);
        createDto.setReason("测试维修审核");
        Aftersale created = aftersaleService.createAftersale(orderItemId, createDto, userToken);
        created.setShopId(shopId);
        aftersaleDao.save(created, userToken);

        ConfirmAftersaleDto dto = new ConfirmAftersaleDto();
        dto.setConfirm(true);
        dto.setConclusion("同意维修");

        aftersaleService.confirmAftersale(shopId, created.getId(), dto, userToken);

        Aftersale confirmed = aftersaleService.getAftersaleByIdForShop(shopId, created.getId(), userToken);
        assertEquals(Aftersale.STATUS_PROCESSING, confirmed.getStatus());
    }

    @Test
    void testConfirmAftersaleWithRefundType() {
        Long shopId = 1L;
        Long orderItemId = 209L;
        CreateAftersaleDto createDto = new CreateAftersaleDto();
        createDto.setType(Aftersale.TYPE_REFUND);
        createDto.setQuantity(1L);
        createDto.setReason("测试退款审核");
        Aftersale created = aftersaleService.createAftersale(orderItemId, createDto, userToken);
        created.setShopId(shopId);
        aftersaleDao.save(created, userToken);

        ConfirmAftersaleDto dto = new ConfirmAftersaleDto();
        dto.setConfirm(true);
        dto.setConclusion("同意退款");

        aftersaleService.confirmAftersale(shopId, created.getId(), dto, userToken);

        Aftersale confirmed = aftersaleService.getAftersaleByIdForShop(shopId, created.getId(), userToken);
        assertEquals(Aftersale.STATUS_FINISHED, confirmed.getStatus());
    }

    @Test
    void testReceiveAftersaleWithExchange() {
        Long shopId = 1L;
        Long orderItemId = 210L;
        CreateAftersaleDto createDto = new CreateAftersaleDto();
        createDto.setType(Aftersale.TYPE_EXCHANGE);
        createDto.setQuantity(1L);
        createDto.setReason("测试换货验收");
        Aftersale created = aftersaleService.createAftersale(orderItemId, createDto, userToken);
        created.setShopId(shopId);
        created.setStatus(Aftersale.STATUS_WAIT_RECEIVE);
        aftersaleDao.save(created, userToken);

        ReceiveAftersaleDto dto = new ReceiveAftersaleDto();
        dto.setConfirm(true);
        dto.setConclusion("验收通过");
        dto.setSerialNo("SN789");

        aftersaleService.receiveAftersale(shopId, created.getId(), dto, userToken);

        Aftersale received = aftersaleService.getAftersaleByIdForShop(shopId, created.getId(), userToken);
        assertEquals(Aftersale.STATUS_WAIT_SEND_OUT, received.getStatus()); // 换货应该变为待寄出
        assertEquals("SN789", received.getSerialNo());
    }

    @Test
    void testModifyAftersaleWithOnlyReason() {
        Long orderItemId = 211L;
        CreateAftersaleDto createDto = new CreateAftersaleDto();
        createDto.setType(Aftersale.TYPE_RETURN);
        createDto.setQuantity(1L);
        createDto.setReason("原原因");
        Aftersale created = aftersaleService.createAftersale(orderItemId, createDto, userToken);

        ModifyAftersaleDto dto = new ModifyAftersaleDto();
        dto.setReason("只修改原因");
        dto.setConsignee(null); // 不修改收货信息

        aftersaleService.modifyAftersale(created.getId(), dto, userToken);

        Aftersale updated = aftersaleService.getAftersaleById(created.getId(), userToken);
        assertEquals("只修改原因", updated.getReason());
    }

    @Test
    void testGetAllAftersalesWithTypeAndState() {
        Long shopId = 1L;
        Long orderItemId = 212L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试类型和状态查询");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto, userToken);
        created.setShopId(shopId);
        aftersaleDao.save(created, userToken);

        PageDto<Aftersale> result = aftersaleService.getAllAftersales(shopId, Aftersale.TYPE_RETURN, Aftersale.STATUS_NEW, null, null, 1, 10, userToken);
        assertNotNull(result);
        assertTrue(result.getList().stream().anyMatch(a -> a.getId().equals(created.getId())));
    }

    @Test
    void testGetAllAftersalesWithTimeRangeAndType() {
        Long shopId = 1L;
        Long orderItemId = 213L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试时间范围和类型");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto, userToken);
        created.setShopId(shopId);
        aftersaleDao.save(created, userToken);

        String beginTimeStr = "2024-01-01 00:00:00";
        String endTimeStr = "2024-12-31 23:59:59";

        PageDto<Aftersale> result = aftersaleService.getAllAftersales(shopId, Aftersale.TYPE_RETURN, null, beginTimeStr, endTimeStr, 1, 10, userToken);
        assertNotNull(result);
    }

    @Test
    void testGetAllAftersalesWithTimeRangeAndState() {
        Long shopId = 1L;
        Long orderItemId = 214L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试时间范围和状态");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto, userToken);
        created.setShopId(shopId);
        aftersaleDao.save(created, userToken);

        String beginTimeStr = "2024-01-01 00:00:00";
        String endTimeStr = "2024-12-31 23:59:59";

        PageDto<Aftersale> result = aftersaleService.getAllAftersales(shopId, null, Aftersale.STATUS_NEW, beginTimeStr, endTimeStr, 1, 10, userToken);
        assertNotNull(result);
    }

    @Test
    void testGetAllAftersalesWithTimeRangeTypeAndState() {
        Long shopId = 1L;
        Long orderItemId = 215L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试时间范围、类型和状态");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto, userToken);
        created.setShopId(shopId);
        aftersaleDao.save(created, userToken);

        String beginTimeStr = "2024-01-01 00:00:00";
        String endTimeStr = "2024-12-31 23:59:59";

        PageDto<Aftersale> result = aftersaleService.getAllAftersales(shopId, Aftersale.TYPE_RETURN, Aftersale.STATUS_NEW, beginTimeStr, endTimeStr, 1, 10, userToken);
        assertNotNull(result);
    }
}


