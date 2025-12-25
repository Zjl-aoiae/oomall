package cn.edu.xmu.oomall.aftersale.dao;

import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import cn.edu.xmu.oomall.aftersale.mapper.AftersaleRepository;
import cn.edu.xmu.oomall.aftersale.mapper.po.Aftersale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class AftersaleDaoTest {

    @Mock
    private AftersaleRepository aftersaleRepository;

    @InjectMocks
    private AftersaleDao aftersaleDao;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("findById 参数为空或非法时返回 null")
    void findByIdWithInvalidIdReturnsNull() {
        assertThat(aftersaleDao.findById(null)).isNull();
        assertThat(aftersaleDao.findById(0L)).isNull();
        verifyNoInteractions(aftersaleRepository);
    }

    @Test
    @DisplayName("findById 查询不到数据返回 null")
    void findByIdNotFoundReturnsNull() {
        when(aftersaleRepository.findById(2L)).thenReturn(Optional.empty());

        assertThat(aftersaleDao.findById(2L)).isNull();
        verify(aftersaleRepository).findById(2L);
    }

    @Test
    @DisplayName("findById 成功时将实体转换为 BO")
    void findByIdReturnsBo() {
        Aftersale entity = buildEntity();
        when(aftersaleRepository.findById(1L)).thenReturn(Optional.of(entity));

        AftersaleOrder bo = aftersaleDao.findById(1L);

        assertThat(bo).isNotNull();
        assertThat(bo.getId()).isEqualTo(entity.getId());
        assertThat(bo.getReasonCustomer()).isEqualTo(entity.getReasonCustomer());
        assertThat(bo.getReasonShop()).isEqualTo(entity.getReasonShop());
        assertThat(bo.getConfirmTime()).isEqualTo(entity.getConfirmTime());
        verify(aftersaleRepository).findById(1L);
    }

    @Test
    @DisplayName("findById 查询异常时包装为 RuntimeException")
    void findByIdThrowsRuntimeOnRepositoryError() {
        when(aftersaleRepository.findById(1L)).thenThrow(new RuntimeException("db boom"));

        assertThatThrownBy(() -> aftersaleDao.findById(1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("查询售后单失败");
    }

    @Test
    @DisplayName("save 传入 null 抛出 IllegalArgumentException")
    void saveNullThrows() {
        assertThatThrownBy(() -> aftersaleDao.save(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("不能为空");
        verifyNoInteractions(aftersaleRepository);
    }

    @Test
    @DisplayName("save 会将 BO 转换为实体并调用 repository.save")
    void saveConvertsAndPersists() {
        AftersaleOrder bo = buildBo();

        aftersaleDao.save(bo);

        ArgumentCaptor<Aftersale> captor = ArgumentCaptor.forClass(Aftersale.class);
        verify(aftersaleRepository).save(captor.capture());
        Aftersale saved = captor.getValue();
        assertThat(saved.getId()).isEqualTo(bo.getId());
        assertThat(saved.getReasonCustomer()).isEqualTo(bo.getReasonCustomer());
        assertThat(saved.getReasonShop()).isEqualTo(bo.getReasonShop());
        assertThat(saved.getConfirmTime()).isEqualTo(bo.getConfirmTime());
    }

    @Test
    @DisplayName("save 出现异常时抛出 RuntimeException")
    void savePropagatesException() {
        AftersaleOrder bo = buildBo();
        doThrow(new RuntimeException("db error")).when(aftersaleRepository).save(any(Aftersale.class));

        assertThatThrownBy(() -> aftersaleDao.save(bo))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("保存售后单失败");
    }

    private Aftersale buildEntity() {
        Aftersale entity = new Aftersale();
        entity.setId(1L);
        entity.setType(0);
        entity.setQuantity(2);
        entity.setAddress("addr");
        entity.setContact("c");
        entity.setMobile("m");
        entity.setSerialNo("sn");
        entity.setOrderId(9L);
        entity.setOrderItemId(3);
        entity.setStatus(0);
        entity.setApplyRefundAmount(100L);
        entity.setTime(LocalDateTime.now());
        entity.setResult(0);
        entity.setReasonCustomer("rc");
        entity.setReasonShop("rs");
        entity.setShopId(10L);
        entity.setServiceOrderId("svc");
        entity.setExpressId(7L);
        entity.setConfirmTime(LocalDateTime.now());
        entity.setConfirmedBy(8L);
        return entity;
    }

    private AftersaleOrder buildBo() {
        return AftersaleOrder.builder()
                .id(1L)
                .type(0)
                .quantity(2)
                .address("addr")
                .contact("c")
                .mobile("m")
                .serialNo("sn")
                .orderId(9L)
                .orderItemId(3)
                .status(0)
                .applyRefundAmount(100L)
                .time(LocalDateTime.now())
                .result(0)
                .reasonCustomer("rc")
                .reasonShop("rs")
                .shopId(10L)
                .serviceOrderId("svc")
                .expressId(7L)
                .confirmTime(LocalDateTime.now())
                .confirmedBy(8L)
                .build();
    }
}
