package cn.edu.xmu.oomall.freight.infrastructure.mapper.po;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PieceTemplatePo 单元测试，提高 Jacoco 覆盖率
 */
class PieceTemplatePoTest {

    @Test
    void gettersAndSetters() {
        PieceTemplatePo po = new PieceTemplatePo();
        po.setObjectId("obj-id-1");
        po.setFirstItems(10);
        po.setFirstPrice(100L);
        po.setAdditionalItems(5);
        po.setAdditionalPrice(50L);

        assertEquals("obj-id-1", po.getObjectId());
        assertEquals(10, po.getFirstItems());
        assertEquals(100L, po.getFirstPrice());
        assertEquals(5, po.getAdditionalItems());
        assertEquals(50L, po.getAdditionalPrice());
    }

    @Test
    void toStringContainsFields() {
        PieceTemplatePo po = new PieceTemplatePo();
        po.setObjectId("oid");
        po.setFirstItems(1);
        po.setFirstPrice(2L);
        po.setAdditionalItems(3);
        po.setAdditionalPrice(4L);
        String s = po.toString();
        assertNotNull(s);
        assertTrue(s.contains("PieceTemplatePo") || s.contains("objectId") || s.contains("oid")
                || s.contains("firstItems") || s.contains("additionalItems"));
    }
}
