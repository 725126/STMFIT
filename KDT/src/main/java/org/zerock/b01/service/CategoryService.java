package org.zerock.b01.service;

import org.zerock.b01.dto.CategoryDTO;
import org.zerock.b01.dto.RestoreResult;

import java.util.List;

public interface CategoryService {
    void saveCategoryList(List<CategoryDTO> categories, Long cid);
    RestoreResult restoreCategory(Long caId);
    void updateColor(Long caId, String colorHex);
}
