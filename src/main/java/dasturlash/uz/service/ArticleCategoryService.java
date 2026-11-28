package dasturlash.uz.service;

import dasturlash.uz.entity.ArticleCategoryEntity;
import dasturlash.uz.repository.ArticleCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleCategoryService {
    private final ArticleCategoryRepository repository;

    public void create(String articleId, Integer[] categoryIds){
        List<ArticleCategoryEntity> entityList = new ArrayList<>();
        for(Integer id:categoryIds){
            ArticleCategoryEntity entity = new ArticleCategoryEntity();
            entity.setArticleId(articleId);
            entity.setCategoryId(id);
            entityList.add(entity);
        }
        repository.saveAll(entityList);
    }

    public void create(String articleId, Integer categoryId){
        ArticleCategoryEntity entity = new ArticleCategoryEntity();
        entity.setArticleId(articleId);
        entity.setCategoryId(categoryId);
        repository.save(entity);
    }

    public void deleteByArticleId(String articleId){
        repository.deleteByIdArticleId(articleId);
    }

    public void save(String articleId, Integer[] categoryIds){
        deleteByArticleId(articleId);
        create(articleId, categoryIds);
    }
}
