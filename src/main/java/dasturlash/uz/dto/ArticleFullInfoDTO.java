package dasturlash.uz.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
public class ArticleFullInfoDTO {
    private String id;
    private String title;
    private String description;
    private String content;
    private Integer sharedCount;
    private RegionShortInfoDTO region;
    private List<CategoryShortInfoDTO> categoryList;
    private List<SectionShortInfoDTO> sectionList;
    private LocalDateTime publishedDate;
    private Integer viewCount;
    private Integer likeCount;
    private List<String> tagList;
}