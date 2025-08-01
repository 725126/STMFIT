package org.zerock.b01.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.zerock.b01.domain.Category;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CategoryDTO {
    private Long caId;
    private String caName;
    private int sortOrder;
    private Long cId;
    private boolean operatorOnly;
    private CommunityDTO communityDTO;

    public CategoryDTO(Category category) {
        this.caId = category.getCaId();
        this.caName = category.getCaName();
        this.sortOrder = category.getSortOrder();

        // ⭐⭐⭐ communityDTO를 초기화 ⭐⭐⭐
        if (category.getCommunity() != null) {
            this.communityDTO = new CommunityDTO(category.getCommunity()); // <-- Community 엔티티를 CommunityDTO로 변환해서 할당!
        } else {
            this.communityDTO = null; // 커뮤니티가 없는 경우 null
        }
    }
}
