package dasturlash.uz.controller;

import dasturlash.uz.dto.ArticleDTO;
import dasturlash.uz.dto.ArticleFilterDTO;
import dasturlash.uz.dto.ArticleFullInfoDTO;
import dasturlash.uz.dto.ArticleStatusDTO;
import dasturlash.uz.enums.ProfileRoleEnum;
import dasturlash.uz.mapper.ArticleShortInfoMapper;
import dasturlash.uz.service.ArticleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/article")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService service;

    // 1. CREATE (Moderator) status(NotPublished)
    // Request: (title,description,content,imageId, regionId, categoryList[], sectionList[] )
    // Response: ArticleInfoDTO
    @PostMapping("")
    @PreAuthorize("hasRole('MODERATOR')")
    public ResponseEntity<ArticleDTO> create(@Valid @RequestBody ArticleDTO request) {
        return ResponseEntity.ok(service.create(request));
    }

    // 2. Update (Moderator (status to not publish)) (remove old image)
    // Request: (title,description,content,imageId, regionId, categoryList[], sectionList[])
    // Response: ArticleInfoDTO
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MODERATOR')")
    public ResponseEntity<ArticleDTO> update(@Valid @RequestBody ArticleDTO request,
                                             @PathVariable String id) {
        return ResponseEntity.ok(service.update(id, request));
    }

    // 3. Delete Article (MODERATOR)
    // Request: id
    // Response: "Message"
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MODERATOR')")
    public ResponseEntity<Boolean> delete(@PathVariable String id) {
        return ResponseEntity.ok(service.delete(id));
    }

    // 4. Change status by id (PUBLISHER) (publish,not_publish)
    // Request: id, (status)
    // Response: "Message"
    @PatchMapping("/{id}/status")
    public ResponseEntity<Boolean> changeStatus(@PathVariable String id,
                                                @Valid @RequestBody ArticleStatusDTO request) {
        return ResponseEntity.ok(service.changeStatus(id, request));
    }

    // 5. Get Last N Article By sectionId  ordered_by_created_date desc
    //         (Berilgan section (bo'lim) bo'yicha oxirgi N-ta published bo'lgan article ni return qiladi.)
    //                 (Pagination bilan ishlaydigan qilish kerak)
    // ArticleShortInfo
    @GetMapping("/section/{section_id}")
    public ResponseEntity<List<ArticleShortInfoMapper>> getLastNBySectionId(@PathVariable(value = "section_id") Integer sectionId,
                                                                            @RequestParam(value = "size", defaultValue = "50") Integer size) {
        String[] arr = new String[0];
        return ResponseEntity.ok(service.getLastNBySectionAndNotIn(sectionId, arr, size));
    }

    // 6. Get Last 12 published Article except given id list ordered_by_created_date
    //        ([1,2,3,])
    //        (Berilgan Article-lardan tashqarida oxirgi qo'shilgan 12-ta article-ning return qiladi.
    //         (Article-larning id-lari kelasi, shu berilgan article-larndan tashqari bo'lgan article-larni 12-tasini return qilamiz.)
    //         (Pagination bilan ishlaydigan qilish kerak)
    //         ArticleShortInfo

    @PostMapping("/except")
    public ResponseEntity<List<ArticleShortInfoMapper>> getLast12ByNotIn(@RequestBody String[] ids) {
        return ResponseEntity.ok(service.getLast12ByNotIn(ids));
    }

    // 7. Get Last N Article by categoryId. (Berilgan categoryId bo'yicha eng oxirgi N-ta yangilikni return qiladi)
    //        (Pagination bilan ishlaydigan qilish kerak)
    //        ArticleShortInfo
    @GetMapping("/category/{category_id}")
    public ResponseEntity<List<ArticleShortInfoMapper>> getLastNByCategoryId(@PathVariable(value = "category_id") Integer categoryId,
                                                                             @RequestParam(value = "size", defaultValue = "50") Integer size) {
        return ResponseEntity.ok(service.getLastNByCategoryId(categoryId, size));
    }

    // 8. Get Last N Article by regionId. (Berilgan regionId bo'yicha eng oxirgi N-ta yangilikni return qiladi)
    //        (Pagination bilan ishlaydigan qilish kerak)
    //        ArticleFullInfo
    @GetMapping("/region/{region_id}")
    public ResponseEntity<List<ArticleShortInfoMapper>> getLastNByRegionId(@PathVariable(value = "region_id") Integer regionId,
                                                                           @RequestParam(value = "size", defaultValue = "50") Integer size) {
        return ResponseEntity.ok(service.getLastNByRegionId(regionId, size));
    }

    // 9. Get Article By Id And Lang
    //        ArticleFullInfo
    @GetMapping("/{id}")
    public ResponseEntity<ArticleFullInfoDTO> getById(@PathVariable(value = "id") String id,
                                                      @RequestHeader(value = "lang", defaultValue = "uz") String lang) {
        return ResponseEntity.ok(service.getById(id, lang));
    }

    //11. Get Last 4 Article By sectionId, except given article id.
    //        (Berilgan SectionId bo'yicha oxirgi 4-ta maqolani return qiladi. Berilgan maqolaning id-sidan tash)
    //        ArticleShortInfo
    @PostMapping("/section/{section_id}/except")
    public ResponseEntity<List<ArticleShortInfoMapper>> getLast4BySectionAndNotIn(@PathVariable(value = "section_id") Integer sectionId,
                                                                                  @RequestBody String[] ids) {
        return ResponseEntity.ok(service.getLastNBySectionAndNotIn(sectionId, ids, 4));
    }

    // 12. Get 4 most read articles, except given article id . (Ko'p oqilgan oxirgi 4-ta yangilikni return qiladi, berilgan maqoldagan tashqari)
    //        ArticleShortInfo
    @PostMapping("/most-read")
    public ResponseEntity<List<ArticleShortInfoMapper>> getMostReadByNotIn(@RequestBody String[] ids) {
        return ResponseEntity.ok(service.getMostRead4ByNotIn(ids));
    }

    // 13. Increase Article View Count by Article Id
    //          (article_id)
    @PostMapping("/{id}/increase-view-count")
    public ResponseEntity<Boolean> increaseViewCount(@PathVariable String id) {
        return ResponseEntity.ok(service.increaseViewCount(id));
    }

    // 14. Increase Share View Count by Article Id
    //             (article_id)
    @PostMapping("/{id}/increase-share-count")
    public ResponseEntity<Boolean> increaseShareCount(@PathVariable String id) {
        return ResponseEntity.ok(service.increaseShareCount(id));
    }

    // 15.
    @PostMapping("/filter/user")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<ArticleShortInfoMapper>> filterArticleUser(@RequestBody ArticleFilterDTO filterDTO,
                                                                          @RequestParam Integer page,
                                                                          @RequestParam Integer size) {
        return ResponseEntity.ok(service.filterArticle(filterDTO, page, size, ProfileRoleEnum.ROLE_USER));
    }

    // 16.
    @PostMapping("/filter/moderator")
    @PreAuthorize("hasRole('MODERATOR')")
    public ResponseEntity<List<ArticleShortInfoMapper>> filterArticleModerator(@RequestBody ArticleFilterDTO filterDTO,
                                                                               @RequestParam Integer page,
                                                                               @RequestParam Integer size) {
        return ResponseEntity.ok(service.filterArticle(filterDTO, page, size, ProfileRoleEnum.ROLE_MODERATOR));
    }

    // 17.
    @PostMapping("/filter/publisher")
    @PreAuthorize("hasRole('PUBLISHER')")
    public ResponseEntity<List<ArticleShortInfoMapper>> filterArticlePublisher(@RequestBody ArticleFilterDTO filterDTO,
                                                                               @RequestParam Integer page,
                                                                               @RequestParam Integer size) {
        return ResponseEntity.ok(service.filterArticle(filterDTO, page, size, ProfileRoleEnum.ROLE_PUBLISHER));
    }
}
