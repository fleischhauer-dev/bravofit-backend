package de.fherfurt.bravofit.storage.services;

import de.fherfurt.bravofit.storage.DataLoader;
import de.fherfurt.bravofit.storage.entities.Tag;
import de.fherfurt.bravofit.storage.entities.User;
import de.fherfurt.bravofit.storage.models.TagCreateModel;
import de.fherfurt.bravofit.storage.models.TagModel;
import de.fherfurt.bravofit.storage.repositories.TagRepository;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.DateFilter;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.SortOrder;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.DefaultFilterParams;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class TagServiceTest {
    @Autowired
    private DataLoader dataLoader;
    @Autowired
    private TagRepository tagRepository;
    @Autowired
    private TagService tagService;
    private User user;
    private Tag tag;
    @PersistenceContext
    private EntityManager entityManager;

    @BeforeEach
    public void beforeEach() {
        dataLoader.clearAll();
        dataLoader.fillAll();
        user = dataLoader.getUser1();
        tag = dataLoader.getTag1();
        entityManager.detach(tag);
    }

    @Test
    public void shouldGetTag() {
        long tagId = tag.getId();
        String userMail = user.getEmail();

        ResponseEntity<TagModel> result = tagService.getTag(userMail, tagId);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(tagId, result.getBody().getId());
    }

    @Test
    public void shouldNotGetTagDueInvalidId() {
        long tagId = tagRepository.count() + 1;
        String userMail = user.getEmail();

        ResponseEntity<TagModel> result = tagService.getTag(userMail, tagId);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    public void shouldCreateTag() {
        String name = "testii";
        TagCreateModel tagCreateModel = new TagCreateModel(name);
        String userMail = user.getEmail();

        ResponseEntity<TagModel> result = tagService.createTag(userMail, tagCreateModel);

        assertEquals(HttpStatus.ACCEPTED, result.getStatusCode());
        TagModel resModel = result.getBody();
        assertNotNull(resModel.getId());
        assertEquals(name, resModel.getName());
    }

    @Test
    public void shouldUpdateTag() {
        long tagId = tag.getId();
        String nameBefore = tag.getName();
        String updateName = "hamburger";
        tag.setName(updateName);
        TagModel updateModel = new TagModel(tag);
        String userMail = user.getEmail();

        ResponseEntity<TagModel> result = tagService.updateTag(userMail, tagId, updateModel);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        TagModel resModel = result.getBody();
        assertEquals(tagId, resModel.getId());
        assertNotEquals(nameBefore, updateName);
        assertEquals(updateName, resModel.getName());
    }

    @Test
    public void shouldNotUpdateTagDueInvalidId() {
        long tagId = tagRepository.count() + 1;
        String updateName = "hamburger";
        tag.setName(updateName);
        TagModel updateModel = new TagModel(tag);
        String userMail = user.getEmail();

        ResponseEntity<TagModel> result = tagService.updateTag(userMail, tagId, updateModel);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    public void shouldNotUpdateTagDueIdMismatch() {
        long tagId = dataLoader.getTag2().getId();
        String updateName = "hamburger";
        tag.setName(updateName);
        TagModel updateModel = new TagModel(tag);
        String userMail = user.getEmail();

        ResponseEntity<TagModel> result = tagService.updateTag(userMail, tagId, updateModel);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    public void shouldDeleteTag() {
        long tagId = tag.getId();
        String userMail = user.getEmail();

        ResponseEntity result = tagService.deleteTag(userMail, tagId);
        Optional<Tag> optionalTag = tagRepository.findById(tagId);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertTrue(optionalTag.isEmpty());
    }

    @Test
    public void shouldNotDeleteTagDueInvalidId() {
        long tagId = tagRepository.count() + 1;
        String userMail = user.getEmail();

        ResponseEntity result = tagService.deleteTag(userMail, tagId);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    public void shouldGetAllTagsWithName() {
        String tagName = tag.getName();
        int pageSize = 5;
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(
                user.getEmail(),
                0,
                pageSize,
                "id",
                SortOrder.ASC,
                DateFilter.POST,
                0
        );

        ResponseEntity<List<TagModel>> response = tagService.getAllTags(tagName, defaultFilterParams);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertFalse(response.getBody().isEmpty());
        List<TagModel> resList = response.getBody();
        assertEquals(2, resList.size());
        TagModel model = resList.get(0);
        TagModel model1 = resList.get(1);
        assertTrue(model.getName().contains(tagName));
        assertTrue(model1.getName().contains(tagName));
    }

    @Test
    public void shouldGetAllTagsEmpty() {
        String tagName = "x";
        int pageSize = 5;
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(
                user.getEmail(),
                0,
                pageSize,
                "id",
                SortOrder.ASC,
                DateFilter.POST,
                0
        );

        ResponseEntity<List<TagModel>> response = tagService.getAllTags(tagName, defaultFilterParams);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
    }
}
