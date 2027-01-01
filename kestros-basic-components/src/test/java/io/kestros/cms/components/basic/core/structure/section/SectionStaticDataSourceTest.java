package io.kestros.cms.components.basic.core.structure.section;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import io.kestros.cms.assets.api.exceptions.AssetCollectionRetrievalException;
import io.kestros.cms.components.basic.core.BaseDataSourceTest;
import java.util.HashMap;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;

/**
 * The Section dialog saves its Background Image as {@code backgroundImagePath}; the data source
 * read only {@code backgroundImage}, so the field did nothing (#2855). Existing content uses both
 * names, so both are read, the dialog's first.
 */
public class SectionStaticDataSourceTest extends BaseDataSourceTest {

  private final Map<String, Object> properties = new HashMap<>();

  @Override
  public void doComponentSetup() throws AssetCollectionRetrievalException {
  }

  @Test
  @Override
  public void testToSyntheticResource() throws AssetCollectionRetrievalException {
    properties.put("backgroundImagePath", "/content/assets/dialog.png");

    Resource syntheticResource = sectionAt("/content/section/synthetic")
        .toSyntheticResource(context.resourceResolver(), "/parent");

    assertEquals("/synthetics/parent/synthetic", syntheticResource.getPath());
    assertEquals("/content/assets/dialog.png",
        syntheticResource.getValueMap().get("backgroundImage", String.class));
  }

  private SectionStaticDataSource sectionAt(String path) {
    Resource resource = context.create().resource(path, properties);
    context.request().setResource(resource);
    return context.request().adaptTo(SectionStaticDataSource.class);
  }

  @Test
  public void testGetBackgroundImageReadsWhatTheDialogSaves() {
    properties.put("backgroundImagePath", "/content/assets/dialog.png");

    assertEquals("/content/assets/dialog.png",
        sectionAt("/content/section/dialog").getBackgroundImage());
  }

  @Test
  public void testGetBackgroundImageStillReadsExistingBackgroundImageContent() {
    properties.put("backgroundImage", "/content/assets/existing.png");

    assertEquals("/content/assets/existing.png",
        sectionAt("/content/section/existing").getBackgroundImage());
  }

  @Test
  public void testGetBackgroundImagePrefersTheDialogsProperty() {
    properties.put("backgroundImagePath", "/content/assets/dialog.png");
    properties.put("backgroundImage", "/content/assets/existing.png");

    assertEquals("/content/assets/dialog.png",
        sectionAt("/content/section/both").getBackgroundImage());
  }

  @Test
  public void testGetBackgroundImageIsNullWhenNeitherIsSet() {
    assertNull(sectionAt("/content/section/none").getBackgroundImage());
  }

  @Test
  public void testGetBackgroundImageIsNullWhenTheDialogsPropertyIsEmpty() {
    properties.put("backgroundImagePath", "");

    assertNull(sectionAt("/content/section/empty").getBackgroundImage());
  }

  @Test
  public void testGetBackgroundImageReadsExistingContentWhenTheDialogsPropertyIsEmpty() {
    properties.put("backgroundImagePath", "");
    properties.put("backgroundImage", "/content/assets/existing.png");

    assertEquals("/content/assets/existing.png",
        sectionAt("/content/section/empty-dialog").getBackgroundImage());
  }
}
