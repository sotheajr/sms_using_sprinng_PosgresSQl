package com.school.inventory;

import com.school.common.exception.BadRequestException;
import com.school.inventory.dto.CreateStockMovementRequest;
import com.school.inventory.dto.ItemDto;
import com.school.inventory.dto.StockMovementDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private ItemCategoryRepository categoryRepository;
    @Mock
    private SupplierRepository supplierRepository;
    @Mock
    private ItemRepository itemRepository;
    @Mock
    private StockMovementRepository stockMovementRepository;

    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService(
                categoryRepository,
                supplierRepository,
                itemRepository,
                stockMovementRepository
        );
    }

    @Test
    @DisplayName("ដកទំនិញចេញពីស្តុកលើសចំនួនដែលមាន → ត្រូវបដិសេធ (BadRequestException)")
    void recordStockMovement_out_insufficient_throwsBadRequest() {
        Item item = new Item();
        item.setNameKm("សៀវភៅគណិតវិទ្យា");
        item.setStockQty(5);
        item.setUnit("ក្បាល");

        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));

        CreateStockMovementRequest req = new CreateStockMovementRequest();
        req.setItemId(10L);
        req.setMovementType("OUT");
        req.setQty(10); // 10 > 5

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                inventoryService.recordStockMovement(req, 1L, "developer")
        );

        assertTrue(ex.getMessage().contains("ស្តុកទំនិញមិនគ្រប់គ្រាន់ឡើយ"));
        assertEquals(5, item.getStockQty());
        verify(stockMovementRepository, never()).save(any(StockMovement.class));
    }

    @Test
    @DisplayName("ទំនិញជិតអស់ស្តុក (stockQty <= minQty) → បង្ហាញជា Low Stock")
    void getLowStockItems_returnsItemsAtOrBelowMinQty() {
        Item item1 = new Item();
        item1.setSku("SKU-PEN-001");
        item1.setNameKm("ប៊ិចសរសេរ");
        item1.setStockQty(3);
        item1.setMinQty(5); // 3 <= 5 -> Low Stock

        when(itemRepository.findLowStockItems(1L)).thenReturn(List.of(item1));

        List<ItemDto> lowStock = inventoryService.getLowStockItems(1L);

        assertEquals(1, lowStock.size());
        assertTrue(lowStock.get(0).isLowStock());
        assertEquals(3, lowStock.get(0).getStockQty());
    }
}
