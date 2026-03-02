package cn.edu.xmu.oomall.freight.domain.bo.divide;

import cn.edu.xmu.oomall.freight.domain.bo.ProductItem;
import cn.edu.xmu.oomall.freight.domain.bo.template.Piece;
import cn.edu.xmu.oomall.freight.domain.bo.template.TemplateType;
import cn.edu.xmu.oomall.freight.domain.bo.template.Weight;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Item类测试
 */
public class ItemTest {

    /**
     * 测试Item构造函数和基本方法
     */
    @Test
    void testItemConstructor() {
        Item item = new Item(1L, 100L, 50);
        assertEquals(1L, item.getId());
        assertEquals(100L, item.getProductId());
        assertEquals(50, item.getCount());
        assertEquals(1, item.getQuantity());
    }

    /**
     * 测试Item的incr方法
     */
    @Test
    void testItemIncr() {
        Item item = new Item(1L, 100L, 50);
        assertEquals(1, item.getQuantity());
        item.incr();
        assertEquals(2, item.getQuantity());
        item.incr();
        assertEquals(3, item.getQuantity());
    }

    /**
     * 测试Item的equals方法
     */
    @Test
    void testItemEquals() {
        Item item1 = new Item(1L, 100L, 50);
        Item item2 = new Item(1L, 100L, 60); // count不同，但id和productId相同
        Item item3 = new Item(2L, 100L, 50); // id不同
        Item item4 = new Item(1L, 200L, 50); // productId不同

        assertEquals(item1, item2); // id和productId相同，应该相等
        assertNotEquals(item1, item3); // id不同
        assertNotEquals(item1, item4); // productId不同
        assertEquals(item1, item1); // 自己等于自己
        assertNotEquals(item1, null); // 不等于null
        assertNotEquals(item1, "not an item"); // 不等于其他类型
    }

    /**
     * 测试Item的hashCode方法
     */
    @Test
    void testItemHashCode() {
        Item item1 = new Item(1L, 100L, 50);
        Item item2 = new Item(1L, 100L, 60); // count不同，但id和productId相同
        Item item3 = new Item(2L, 100L, 50); // id不同

        assertEquals(item1.hashCode(), item2.hashCode()); // id和productId相同，hashCode应该相同
        assertNotEquals(item1.hashCode(), item3.hashCode()); // id不同，hashCode应该不同
    }

    /**
     * 测试extractToSingle - 计重模式
     */
    @Test
    void testExtractToSingleWeight() {
        List<ProductItem> productItems = new ArrayList<>();
        // ProductItem 构造函数: orderItemId, productId, price, weight, freeShipThreshold, quantity
        productItems.add(new ProductItem(1L, 100L, 50L, 1000, 1L, 2)); // 重量1000，数量2
        productItems.add(new ProductItem(2L, 200L, 60L, 2000, 1L, 1)); // 重量2000，数量1

        TemplateType templateType = new Weight();
        Integer packSize = 5000; // 包裹大小5000

        Collection<Item> items = Item.extractToSingle(productItems, templateType, packSize);
        assertNotNull(items);
        assertEquals(3, items.size()); // 应该展开为3个Item（2+1）
    }

    /**
     * 测试extractToSingle - 计件模式
     */
    @Test
    void testExtractToSinglePiece() {
        List<ProductItem> productItems = new ArrayList<>();
        // ProductItem 构造函数: orderItemId, productId, price, weight, freeShipThreshold, quantity
        productItems.add(new ProductItem(1L, 100L, null, null, 1L, 2)); // 数量2
        productItems.add(new ProductItem(2L, 200L, null, null, 1L, 1)); // 数量1

        TemplateType templateType = new Piece();
        Integer packSize = 100; // 包裹大小100

        Collection<Item> items = Item.extractToSingle(productItems, templateType, packSize);
        assertNotNull(items);
        assertEquals(3, items.size()); // 应该展开为3个Item（2+1）
    }

    /**
     * 测试extractToSingle - 超过包裹大小的商品被过滤
     */
    @Test
    void testExtractToSingleFilterOversized() {
        List<ProductItem> productItems = new ArrayList<>();
        // ProductItem 构造函数: orderItemId, productId, price, weight, freeShipThreshold, quantity
        productItems.add(new ProductItem(1L, 100L, 50L, 1000, 1L, 2)); // 重量1000，小于包裹大小
        productItems.add(new ProductItem(2L, 200L, 60L, 6000, 1L, 1)); // 重量6000，超过包裹大小，应该被过滤

        TemplateType templateType = new Weight();
        Integer packSize = 5000; // 包裹大小5000

        Collection<Item> items = Item.extractToSingle(productItems, templateType, packSize);
        assertNotNull(items);
        assertEquals(2, items.size()); // 只有第一个商品的2个Item
    }

    /**
     * 测试mergeItems - 合并相同Item
     */
    @Test
    void testMergeItems() {
        Collection<Collection<Item>> items = new ArrayList<>();
        List<Item> pack1 = new ArrayList<>();
        pack1.add(new Item(1L, 100L, 50));
        pack1.add(new Item(1L, 100L, 50)); // 相同的Item，应该合并
        pack1.add(new Item(2L, 200L, 60));
        items.add(pack1);

        Collection<Collection<Item>> merged = Item.mergeItems(items);
        assertNotNull(merged);
        assertEquals(1, merged.size());
        Collection<Item> mergedPack = merged.iterator().next();
        assertEquals(2, mergedPack.size()); // 应该合并为2个Item（1个数量为2，1个数量为1）
    }

    /**
     * 测试mergeItems - 空集合
     */
    @Test
    void testMergeItemsEmpty() {
        Collection<Collection<Item>> items = new ArrayList<>();
        Collection<Collection<Item>> merged = Item.mergeItems(items);
        assertNotNull(merged);
        assertTrue(merged.isEmpty());
    }

    /**
     * 测试gotProductItems
     */
    @Test
    void testGotProductItems() {
        List<ProductItem> productItems = new ArrayList<>();
        // ProductItem 构造函数: orderItemId, productId, price, weight, freeShipThreshold, quantity
        productItems.add(new ProductItem(1L, 100L, 50L, 1000, 1L, 2));
        productItems.add(new ProductItem(2L, 200L, 60L, 2000, 1L, 1));

        Collection<Collection<Item>> items = new ArrayList<>();
        List<Item> pack1 = new ArrayList<>();
        // Item 构造函数: Long id, Long productId, Integer count
        // 注意：Item的id对应ProductItem的orderItemId，Item的productId对应ProductItem的productId
        // Item的count应该与ProductItem的weight或quantity匹配，取决于模板类型
        // 这里Item的id和productId必须与ProductItem的orderItemId和productId完全匹配
        pack1.add(new Item(1L, 100L, 1000)); // orderItemId=1L, productId=100L
        pack1.add(new Item(2L, 200L, 2000)); // orderItemId=2L, productId=200L
        items.add(pack1);

        Collection<Collection<ProductItem>> result = Item.gotProductItems(productItems, items);
        assertNotNull(result);
        assertEquals(1, result.size());
        Collection<ProductItem> resultPack = result.iterator().next();
        assertEquals(2, resultPack.size());
        
        // 验证返回的ProductItem数量正确
        ProductItem[] resultArray = resultPack.toArray(new ProductItem[0]);
        assertEquals(1L, resultArray[0].getOrderItemId());
        assertEquals(100L, resultArray[0].getProductId());
    }
    
    /**
     * 测试gotProductItems - Item与ProductItem不匹配的情况
     */
    @Test
    void testGotProductItemsWithMismatch() {
        List<ProductItem> productItems = new ArrayList<>();
        productItems.add(new ProductItem(1L, 100L, 50L, 1000, 1L, 2));

        Collection<Collection<Item>> items = new ArrayList<>();
        List<Item> pack1 = new ArrayList<>();
        pack1.add(new Item(999L, 100L, 1000)); // orderItemId不匹配

        items.add(pack1);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Item.gotProductItems(productItems, items));
        assertTrue(e.getMessage().contains("No matching ProductItem"));
        assertTrue(e.getMessage().contains("999"));
        assertTrue(e.getMessage().contains("100"));
    }

    /**
     * 测试gotProductItems - 空集合
     */
    @Test
    void testGotProductItemsEmpty() {
        List<ProductItem> productItems = new ArrayList<>();
        Collection<Collection<Item>> items = new ArrayList<>();
        
        Collection<Collection<ProductItem>> result = Item.gotProductItems(productItems, items);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
