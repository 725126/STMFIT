package org.zerock.b01.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.util.List;

@Getter
@ToString
public class PageResponseDTO<E> {

    private int page;
    private int size;
    private int total;

    private int start;
    private int end;

    private boolean prev;
    private boolean next;

    private boolean hasNext;

    private List<E> dtoList;

    @Builder(builderMethodName = "withAll")
    public PageResponseDTO(PageRequestDTO pageRequestDTO, List<E> dtoList, int total) {
        if (total <= 0) {
            return;
        }

        this.page = pageRequestDTO.getPage();
        this.size = pageRequestDTO.getSize();
        this.total = total;
        this.dtoList = dtoList;

        this.end = (int) (Math.ceil(this.page / 10.0)) * 10;
        this.start = Math.max(this.end - 9, 1);
        int last = (int) (Math.ceil((total / (double) size)));

        this.end = end > last ? last : end;
        this.prev = this.start > 1;
        this.next = total > this.end * this.size;

        if(this.size <= 5){
            this.hasNext = this.page < last;
        } else {
            this.hasNext = this.page < last - 1;
        }
    }

    public static <E> PageResponseDTO<E> fromZeroBased(PageRequestDTO pageRequestDTO, List<E> dtoList, int total) {
        PageResponseDTO<E> dto = PageResponseDTO.<E>withAll()
                .pageRequestDTO(pageRequestDTO)
                .dtoList(dtoList)
                .total(total)
                .build();

        // ✅ 기존 계산은 유지하고, hasNext만 정확하게 덮어씌움
        dto.hasNext = (dto.page + 1) * dto.size < dto.total;

        return dto;
    }
}
