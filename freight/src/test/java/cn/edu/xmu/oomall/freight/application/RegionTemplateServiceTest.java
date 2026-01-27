package cn.edu.xmu.oomall.freight.application;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.freight.model.FreightReturnNo;
import cn.edu.xmu.oomall.freight.ShopTestApplication;
import cn.edu.xmu.oomall.freight.domain.RegionRepository;
import cn.edu.xmu.oomall.freight.domain.TemplateRepository;
import cn.edu.xmu.oomall.freight.domain.bo.template.PieceTemplate;
import cn.edu.xmu.oomall.freight.domain.bo.template.Template;
import cn.edu.xmu.oomall.freight.domain.bo.template.WeightTemplate;
import cn.edu.xmu.oomall.freight.domain.bo.template.RegionTemplate;
import cn.edu.xmu.oomall.freight.domain.template.RegionTemplateRepository;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * RegionTemplateService 单元测试，提高 Jacoco 覆盖率
 */
@SpringBootTest(classes = ShopTestApplication.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class RegionTemplateServiceTest {

    @Resource
    private RegionTemplateService regionTemplateService;

    @MockitoBean
    private RegionTemplateRepository regionTemplateRepository;

    @MockitoBean
    private TemplateReuseService templateReuseService;

    @MockitoBean
    private TemplateRepository templateRepository;

    @MockitoBean
    private RedisUtil redisUtil;

    @MockitoBean
    private RegionRepository regionRepository;

    @Test
    void findRegionTemplateByIdWhenNotFound() {
        when(regionTemplateRepository.findById(999999L)).thenReturn(Optional.empty());

        BusinessException e = assertThrows(BusinessException.class,
                () -> regionTemplateService.findRegionTemplateById(999999L));
        assertEquals(ReturnNo.RESOURCE_ID_NOTEXIST, e.getErrno());
        verify(regionTemplateRepository).findById(999999L);
    }

    @Test
    void findRegionTemplateByIdWhenFound() {
        RegionTemplate stub = new PieceTemplate();
        stub.setId(1L);
        stub.setTemplateId(23L);
        when(regionTemplateRepository.findById(1L)).thenReturn(Optional.of(stub));

        RegionTemplate result = regionTemplateService.findRegionTemplateById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(23L, result.getTemplateId());
        verify(regionTemplateRepository).findById(1L);
    }

    @Test
    void retrieveRegionTemplateById() {
        Template template = new Template();
        template.setId(2L);
        template.setShopId(1L);
        template.setTemplateBean(Template.PIECE);
        when(templateReuseService.findTemplateById(1L, 2L)).thenReturn(template);

        RegionTemplate rt1 = new PieceTemplate();
        rt1.setId(101L);
        when(regionTemplateRepository.retrieveByTemplate(eq(template), eq(1), eq(10)))
                .thenReturn(List.of(rt1));

        List<RegionTemplate> result = regionTemplateService.retrieveRegionTemplateById(1L, 2L, 1, 10);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(101L, result.get(0).getId());
        verify(templateReuseService).findTemplateById(1L, 2L);
        verify(regionTemplateRepository).retrieveByTemplate(template, 1, 10);
    }

    @Test
    void deleteRegionTemplate() {
        RegionTemplate rt = new PieceTemplate();
        rt.setId(106L);
        rt.setTemplateId(2L);
        rt.setRegionIds(Arrays.asList(2L, 3L));
        when(regionTemplateRepository.findById(106L)).thenReturn(Optional.of(rt));

        Template template = new Template();
        template.setId(2L);
        template.setTemplateBean(Template.PIECE);
        when(templateRepository.findById(1L, 2L)).thenReturn(Optional.of(template));

        when(regionTemplateRepository.delete(eq(template), anyLong())).thenReturn(List.of("k"));

        regionTemplateService.deleteRegionTemplate(1L, 106L);

        verify(regionTemplateRepository).findById(106L);
        verify(templateRepository).findById(1L, 2L);
        verify(regionTemplateRepository, times(2)).delete(eq(template), anyLong());
    }

    @Test
    void deleteRegionTemplateWhenRegionIdsEmpty() {
        RegionTemplate rt = new PieceTemplate();
        rt.setId(107L);
        rt.setTemplateId(2L);
        rt.setRegionIds(null);
        when(regionTemplateRepository.findById(107L)).thenReturn(Optional.of(rt));

        Template template = new Template();
        template.setId(2L);
        when(templateRepository.findById(1L, 2L)).thenReturn(Optional.of(template));

        regionTemplateService.deleteRegionTemplate(1L, 107L);

        verify(regionTemplateRepository).findById(107L);
        verify(templateRepository).findById(1L, 2L);
        verify(regionTemplateRepository, never()).delete(any(), anyLong());
    }

    @Test
    void updateRegionTemplateWhenTemplateNotMatch() {
        RegionTemplate bo = new PieceTemplate();
        bo.setId(106L);
        bo.setTemplateId(2L);
        bo.setRegionIds(Arrays.asList(2L));

        Template template = new Template();
        template.setId(2L);
        template.setTemplateBean(Template.PIECE);
        when(templateReuseService.findTemplateById(1L, 2L)).thenReturn(template);

        BusinessException e = assertThrows(BusinessException.class, () ->
                regionTemplateService.updateRegionTemplate(1L, bo, Arrays.asList(2L), WeightTemplate.class));
        assertEquals(FreightReturnNo.FREIGHT_TEMPLATENOTMATCH, e.getErrno());
        verify(templateReuseService).findTemplateById(1L, 2L);
    }

    @Test
    void cloneRegionTemplateConfigWhenTargetExists() {
        Template template = new Template();
        template.setId(1L);
        template.setTemplateBean(Template.WEIGHT);
        when(templateReuseService.findTemplateById(1L, 1L)).thenReturn(template);
        when(regionTemplateRepository.retrieveByTemplateAndRegionId(template, 300001L))
                .thenReturn(Optional.of(new WeightTemplate()));

        BusinessException e = assertThrows(BusinessException.class, () ->
                regionTemplateService.cloneRegionTemplateConfig(1L, 1L, 107L, 300001L));
        assertEquals(FreightReturnNo.FREIGHT_REGIONEXIST, e.getErrno());
    }

    @Test
    void cloneRegionTemplateConfigWhenSourceNotExist() {
        Template template = new Template();
        template.setId(1L);
        template.setTemplateBean(Template.WEIGHT);
        when(templateReuseService.findTemplateById(1L, 1L)).thenReturn(template);
        when(regionTemplateRepository.retrieveByTemplateAndRegionId(template, 300002L))
                .thenReturn(Optional.empty());
        when(regionTemplateRepository.retrieveByTemplateAndRegionId(template, 999999L))
                .thenReturn(Optional.empty());

        BusinessException e = assertThrows(BusinessException.class, () ->
                regionTemplateService.cloneRegionTemplateConfig(1L, 1L, 999999L, 300002L));
        assertEquals(ReturnNo.RESOURCE_ID_NOTEXIST, e.getErrno());
    }

    @Test
    void cloneRegionTemplateConfigSuccess() {
        Template template = new Template();
        template.setId(1L);
        template.setTemplateBean(Template.WEIGHT);
        when(templateReuseService.findTemplateById(1L, 1L)).thenReturn(template);
        when(regionTemplateRepository.retrieveByTemplateAndRegionId(template, 300003L))
                .thenReturn(Optional.empty());

        RegionTemplate source = new WeightTemplate();
        source.setId(108L);
        source.setRegionIds(Arrays.asList(248059L));
        when(regionTemplateRepository.retrieveByTemplateAndRegionId(template, 107L))
                .thenReturn(Optional.of(source));
        when(regionTemplateRepository.update(eq(template), any(RegionTemplate.class))).thenReturn("R108");

        assertDoesNotThrow(() ->
                regionTemplateService.cloneRegionTemplateConfig(1L, 1L, 107L, 300003L));
        verify(regionTemplateRepository).update(eq(template), any(RegionTemplate.class));
        verify(redisUtil).del("R108");
    }
}
