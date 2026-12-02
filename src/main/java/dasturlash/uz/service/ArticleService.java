package dasturlash.uz.service;

import dasturlash.uz.dto.*;
import dasturlash.uz.entity.ArticleCategoryEntity;
import dasturlash.uz.entity.ArticleEntity;
import dasturlash.uz.entity.ArticleSectionEntity;
import dasturlash.uz.entity.SectionEntity;
import dasturlash.uz.enums.ArticleStatusEnum;
import dasturlash.uz.enums.ProfileRoleEnum;
import dasturlash.uz.exceptions.AppBadException;
import dasturlash.uz.mapper.ArticleShortInfoMapper;
import dasturlash.uz.repository.ArticleCustomRepository;
import dasturlash.uz.repository.ArticleRepository;
import dasturlash.uz.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ArticleService {
    private final ArticleRepository repository;
    private final ArticleCategoryService articleCategoryService;
    private final ArticleSectionService articleSectionService;
    private final ArticleCustomRepository articleCustomRepository;

    public ArticleDTO create(ArticleDTO dto) {
        ArticleEntity entity = new ArticleEntity();
        entity.setTitle(dto.getTitle());
        entity.setDescription(dto.getDescription());
        entity.setContent(dto.getContent());
        entity.setImageId(dto.getImageId());
        entity.setRegionId(dto.getRegionId());
        entity.setReadTime(dto.getReadTime());
        entity.setModeratorId(SecurityUtil.getCurrentUserId());
        entity.setStatus(ArticleStatusEnum.NOT_PUBLISHED);
        entity.setCreatedDate(LocalDateTime.now());
        entity.setVisible(Boolean.TRUE);
        // Save article
        repository.save(entity);
        // Save categories
        articleCategoryService.save(entity.getId(), dto.getCategoryList());
        // Save sections
        articleSectionService.save(entity.getId(), dto.getSectionList());
        dto.setId(entity.getId());
        return dto;
    }

    //(title,description,content,shared_count,image_id, region_id,category_id)
    public ArticleDTO update(String id, ArticleDTO dto) {
        Optional<ArticleEntity> optional = repository.findByIdAndVisibleTrue(id);
        if (optional.isEmpty()) {
            throw new IllegalArgumentException("Article not found");
        }
        ArticleEntity entity = optional.get();
        entity.setTitle(dto.getTitle());
        entity.setDescription(dto.getDescription());
        entity.setContent(dto.getContent());
        entity.setImageId(dto.getImageId());
        entity.setRegionId(dto.getRegionId());
        entity.setReadTime(dto.getReadTime());
        entity.setStatus(ArticleStatusEnum.NOT_PUBLISHED);
        // Save article
        repository.save(entity);
        // Save categories
        articleCategoryService.save(entity.getId(), dto.getCategoryList());
        // Save sections
        articleSectionService.save(entity.getId(), dto.getSectionList());
        dto.setId(entity.getId());
        return dto;
    }

    public Boolean delete(String id) {
        return repository.updateVisibleById(id) == 1;
    }

    public Boolean changeStatus(String id, ArticleStatusDTO request) {
        return repository.updateStatusById(id, request.getStatus().name()) == 1;
    }

    public List<ArticleShortInfoMapper> getLastNBySectionAndNotIn(Integer sectionId, String[] ids, Integer size) {
        PageRequest pageRequest = PageRequest.of(0, size, Sort.by(Sort.Direction.DESC, "a.createdDate"));
        Page<ArticleShortInfoMapper> pageResponse = repository.findBySectionAndNotIn(sectionId, ids, pageRequest);
        return pageResponse.getContent();
    }

    public List<ArticleShortInfoMapper> getLast12ByNotIn(String[] ids) {
        PageRequest pageRequest = PageRequest.of(0, 12, Sort.by(Sort.Direction.DESC, "createdDate"));
        Page<ArticleShortInfoMapper> pageResponse = repository.findByIdNotIn(ids, pageRequest);
        return pageResponse.getContent();
    }

    public List<ArticleShortInfoMapper> getLastNByCategoryId(Integer categoryId, Integer size) {
        PageRequest pageRequest = PageRequest.of(0, size, Sort.by(Sort.Direction.DESC, "a.createdDate"));
        Page<ArticleShortInfoMapper> pageResponse = repository.findByCategoryId(categoryId, pageRequest);
        return pageResponse.getContent();
    }

    public List<ArticleShortInfoMapper> getLastNByRegionId(Integer regionId, Integer size) {
        PageRequest pageRequest = PageRequest.of(0, size, Sort.by(Sort.Direction.DESC, "createdDate"));
        Page<ArticleShortInfoMapper> pageResponse = repository.findByRegionId(regionId, pageRequest);
        return pageResponse.getContent();
    }

    public ArticleFullInfoDTO getById(String id, String lang) {
        Optional<ArticleEntity> optional = repository.findByIdAndVisibleTrue(id);
        if (optional.isEmpty()) {
            throw new AppBadException("Article not found");
        }
        ArticleEntity entity = optional.get();
        ArticleFullInfoDTO dto = new ArticleFullInfoDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setContent(entity.getContent());
        dto.setSharedCount(entity.getSharedCount());
        dto.setPublishedDate(entity.getPublishedDate());
        dto.setViewCount(entity.getViewCount());
        dto.setLikeCount(0);
        //
        RegionShortInfoDTO region;
        List<SectionShortInfoDTO> sectionList = new LinkedList<>();
        List<CategoryShortInfoDTO> categoryList = new LinkedList<>();
        switch (lang) {
            case "ru" -> {
                region = new RegionShortInfoDTO(entity.getRegion().getRegionKey(), entity.getRegion().getNameRu());
                for (ArticleSectionEntity as : entity.getSectionList()) {
                    sectionList.add(new SectionShortInfoDTO(as.getSectionId(), as.getSection().getNameRu()));
                }
                for (ArticleCategoryEntity ac : entity.getCategoryList()) {
                    categoryList.add(new CategoryShortInfoDTO(ac.getCategory().getCategoryKey(), ac.getCategory().getNameRu()));
                }
            }
            case "en" -> {
                region = new RegionShortInfoDTO(entity.getRegion().getRegionKey(), entity.getRegion().getNameEn());
                for (ArticleSectionEntity as : entity.getSectionList()) {
                    sectionList.add(new SectionShortInfoDTO(as.getSectionId(), as.getSection().getNameEn()));
                }
                for (ArticleCategoryEntity ac : entity.getCategoryList()) {
                    categoryList.add(new CategoryShortInfoDTO(ac.getCategory().getCategoryKey(), ac.getCategory().getNameEn()));
                }
            }
            default -> {
                region = new RegionShortInfoDTO(entity.getRegion().getRegionKey(), entity.getRegion().getNameUz());
                for (ArticleSectionEntity as : entity.getSectionList()) {
                    sectionList.add(new SectionShortInfoDTO(as.getSectionId(), as.getSection().getNameUz()));
                }
                for (ArticleCategoryEntity ac : entity.getCategoryList()) {
                    categoryList.add(new CategoryShortInfoDTO(ac.getCategory().getCategoryKey(), ac.getCategory().getNameUz()));
                }
            }
        }
        dto.setRegion(region);
        dto.setSectionList(sectionList);
        dto.setCategoryList(categoryList);
        return dto;
    }

    public List<ArticleShortInfoMapper> getMostRead4ByNotIn(String[] ids) {
        PageRequest pageRequest = PageRequest.of(0, 4, Sort.by(Sort.Direction.DESC, "viewCount"));
        Page<ArticleShortInfoMapper> pageResponse = repository.findByIdNotIn(ids, pageRequest);
        return pageResponse.getContent();
    }

    // 13. Increase view count
    public Boolean increaseViewCount(String id) {
        Optional<ArticleEntity> optional = repository.findByIdAndVisibleTrue(id);
        if (optional.isEmpty()) {
            return false;
        }
        ArticleEntity entity = optional.get();
        entity.setViewCount((entity.getViewCount() + 1));
        repository.save(entity);
        return true;
    }

    // 14. Increase share count
    public Boolean increaseShareCount(String id) {
        Optional<ArticleEntity> optional = repository.findByIdAndVisibleTrue(id);
        if (optional.isEmpty()) {
            return false;
        }
        ArticleEntity entity = optional.get();
        entity.setSharedCount((entity.getSharedCount() + 1));
        repository.save(entity);
        return true;
    }

    private List<ArticleShortInfoMapper> filter(ArticleFilterDTO filterDTO, PageRequest pageRequest, ProfileRoleEnum role) {
        PageImpl<ArticleEntity> pageResponse = articleCustomRepository.filter(filterDTO, pageRequest, role);
        List<ArticleEntity> entityList = pageResponse.getContent();
        List<ArticleShortInfoMapper> responseList = new LinkedList<>();
        for (ArticleEntity entity : entityList) {
            responseList.add(toShortInfo(entity));
        }
        return responseList;
    }

    public List<ArticleShortInfoMapper> filterArticle(ArticleFilterDTO filterDTO, Integer page, Integer size, ProfileRoleEnum role){
        String order = role.equals(ProfileRoleEnum.ROLE_USER) ? "publishedDate" : "createdDate";
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, order));
        return filter(filterDTO, pageRequest, role);
    }

    private ArticleShortInfoMapper toShortInfo(ArticleEntity entity) {
        ArticleShortInfoMapper shortInfo = new ArticleShortInfoMapper() {
            @Override
            public String getId() {
                return entity.getId();
            }

            @Override
            public String getTitle() {
                return entity.getTitle();
            }

            @Override
            public String getDescription() {
                return entity.getDescription();
            }

            @Override
            public String getImageId() {
                return entity.getImageId();
            }

            @Override
            public LocalDateTime getPublishedDate() {
                return entity.getPublishedDate();
            }
        };

        return shortInfo;
    }
}
