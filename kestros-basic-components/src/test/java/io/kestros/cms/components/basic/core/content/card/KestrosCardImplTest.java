package io.kestros.cms.components.basic.core.content.card;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import io.kestros.cms.assets.api.exceptions.AssetRetrievalException;
import io.kestros.cms.assets.api.models.Asset;
import io.kestros.cms.assets.api.services.AssetRetrievalService;
import io.kestros.cms.components.basic.api.content.AnchorTarget;
import io.kestros.cms.components.basic.api.content.KestrosButton;
import io.kestros.cms.components.basic.api.content.KestrosButtonGroup;
import io.kestros.cms.components.basic.api.content.KestrosHeading;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseSyntheticTest;
import io.kestros.cms.components.basic.core.content.button.KestrosButtonImpl;
import io.kestros.cms.components.basic.core.content.buttongroup.KestrosButtonGroupImpl;
import io.kestros.cms.components.basic.core.content.heading.KestrosHeadingImpl;
import io.kestros.cms.components.basic.core.content.image.KestrosImageImpl;
import io.kestros.cms.components.basic.core.lists.cardlist.CardListStaticDataSource;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import io.kestros.cms.sitebuilding.api.models.BaseContentPage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;

public class KestrosCardImplTest extends BaseSyntheticTest {
  private KestrosCardImpl card;
  private KestrosImage image;
  private KestrosButtonGroup buttonGroup;
  private KestrosHeading title;


  @Override
  public void setupElement() throws ComponentConfigurationException {
    Resource resource = context.create().resource("/content/parent");
    context.currentResource(resource);
    CardListStaticDataSource dataSource = context.request().adaptTo(
            CardListStaticDataSource.class);

    List<ComponentVariation> variations = new ArrayList<>();
    title = new KestrosHeadingImpl(
            "Title",
            "h2",
            dataSource,
            "title",
            "titleElement"
    );
    image = new KestrosImageImpl(
            "/imagePath.jpg",
            "Title Text",
            "http://example.com/image.jpg",
            null,
            null,
            null, null,
            AnchorTarget.SAME_WINDOW,
            dataSource,
            "image",
            "imageElement",
            assetRetrievalService
    );
    buttonGroup = new KestrosButtonGroupImpl(new ArrayList<>(),
            dataSource,
            "buttonGroup",
            "buttonGroupElement"
    );
    card = new KestrosCardImpl(
            "Description",
            title,
            image,
            buttonGroup,
            dataSource,
            "card",
            "forcedResourceName"
    );
  }

  @Override
  public void testToSyntheticResource() {
    Resource syntheticResource = card.toSyntheticResource(getResourceResolver(), "/parent");
    assertNotNull(syntheticResource);
    assertEquals("/synthetics/parent/forcedResourceName", syntheticResource.getPath());
    assertEquals("Description", syntheticResource.getValueMap().get("description", String.class));

    context.request().setResource(syntheticResource);
    CardStaticDataSource cardStaticDataSource = context.request().adaptTo(
            CardStaticDataSource.class);
    assertNotNull(cardStaticDataSource);
    assertEquals("Description", cardStaticDataSource.getDescription());
    assertEquals("/imagePath.jpg",
            cardStaticDataSource.getImage().getValueMap().get("imagePath", String.class));
    assertEquals("Title",
            cardStaticDataSource.getTitle().getValueMap().get("headingText", String.class));
  }

  @Test
  public void testGetTitle() {
    assertEquals("Title", card.getTitle().getValueMap().get("headingText", String.class));
  }

  @Test
  public void testGetDescription() {
    assertEquals("Description", card.getDescription());
  }

  @Test
  public void testGetImageElement() {
    assertNotNull(card.getImageElement());
  }

  @Test
  public void testGetButtonGroupElement() {
    assertNotNull(card.getButtonGroupElement());
  }

  private CardListStaticDataSource newDataSource() {
    Resource resource = context.create().resource("/content/page-card-parent");
    context.currentResource(resource);
    return context.request().adaptTo(CardListStaticDataSource.class);
  }

  /**
   * A card list whose author has chosen a heading level. The level is a property on the list's own
   * resource, which is the resource the data source is adapted from.
   */
  private CardListStaticDataSource newDataSource(String listName, String headingType) {
    Map<String, Object> listProperties = new HashMap<>();
    listProperties.put("headingType", headingType);
    Resource resource = context.create().resource("/content/" + listName, listProperties);
    context.currentResource(resource);
    return context.request().adaptTo(CardListStaticDataSource.class);
  }

  /**
   * A real adapted page rather than a bare mock: BaseResource.getResourceResolver() is final, so a
   * mock NPEs the moment the card asks it for a resolver.
   */
  private BaseContentPage pageWithImage() {
    Map<String, Object> pageProperties = new HashMap<>();
    pageProperties.put("jcr:primaryType", "kes:Page");
    Resource pageResource = context.create().resource("/content/pages/page", pageProperties);
    BaseContentPage page = spy(pageResource.adaptTo(BaseContentPage.class));
    doReturn("Page Title").when(page).getDisplayTitle();
    doReturn("Page Description").when(page).getDisplayDescription();
    doReturn("/content/assets/photo.jpg").when(page).getImagePath();
    return page;
  }

  private ListAppender<ILoggingEvent> attachAppenderToCardLogger() {
    ch.qos.logback.classic.Logger logger
            = (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(
            KestrosCardImpl.class);
    logger.setLevel(Level.TRACE);
    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    logger.addAppender(appender);
    return appender;
  }

  @Test
  public void testCardBuiltFromPageShowsTheAssetsTitleAndDescription() throws Exception {
    Asset asset = mock(Asset.class);
    when(asset.getTitle()).thenReturn("Asset Title");
    when(asset.getDescription()).thenReturn("Asset Description");
    AssetRetrievalService service = mock(AssetRetrievalService.class);
    when(service.getAsset("/content/assets/photo.jpg", null,
            context.resourceResolver())).thenReturn(asset);

    KestrosCardImpl pageCard = new KestrosCardImpl(pageWithImage(), "Read more", newDataSource(), "card",
            "pageCard", service);

    KestrosImage cardImage = pageCard.getImageElement();
    assertNotNull(cardImage);
    assertEquals("Asset Title", cardImage.getImageTitle());
    assertEquals("Asset Title", cardImage.getAltText());
    assertEquals("Asset Description", cardImage.getCaption());
  }

  @Test
  public void testCardBuiltFromPageStillRendersTheImageWhenTheAssetCannotBeResolved()
          throws Exception {
    ListAppender<ILoggingEvent> appender = attachAppenderToCardLogger();
    AssetRetrievalService service = mock(AssetRetrievalService.class);
    when(service.getAsset("/content/assets/photo.jpg", null,
            context.resourceResolver())).thenThrow(new AssetRetrievalException("no such asset"));

    KestrosCardImpl pageCard = new KestrosCardImpl(pageWithImage(), "Read more", newDataSource(), "card",
            "pageCard", service);

    KestrosImage cardImage = pageCard.getImageElement();
    assertNotNull("the image must still render when the asset cannot be resolved", cardImage);
    assertEquals("/content/assets/photo.jpg", cardImage.getImagePath());
    assertNull(cardImage.getImageTitle());

    assertTrue("an unresolvable asset must be logged, not swallowed",
            appender.list.stream().anyMatch(
                    event -> Level.WARN.equals(event.getLevel()) && event.getMessage().contains(
                            "Unable to resolve asset")));
  }

  @Test
  public void testCardBuiltFromPageWarnsWhenThereIsNoAssetRetrievalService() throws Exception {
    ListAppender<ILoggingEvent> appender = attachAppenderToCardLogger();

    KestrosCardImpl pageCard = new KestrosCardImpl(pageWithImage(), "Read more", newDataSource(), "card",
            "pageCard");

    assertNotNull(pageCard.getImageElement());
    assertTrue("a missing AssetRetrievalService must be logged, not silently ignored",
            appender.list.stream().anyMatch(
                    event -> Level.WARN.equals(event.getLevel()) && event.getMessage().contains(
                            "No AssetRetrievalService")));
  }

  /**
   * An unchecked failure from the asset service must not escape the constructor.
   * CardListChildPagesDataSource wraps anything thrown here in a RuntimeException, which loses the
   * whole card list, so one unreadable asset would blank the page rather than drop one caption.
   */
  @Test
  public void testCardStillBuildsWhenTheAssetServiceThrowsAnUncheckedException() throws Exception {
    AssetRetrievalService service = mock(AssetRetrievalService.class);
    when(service.getAsset("/content/assets/photo.jpg", null,
            context.resourceResolver())).thenThrow(new IllegalStateException("resolver closed"));

    KestrosCardImpl pageCard = new KestrosCardImpl(pageWithImage(), "Read more", newDataSource(),
            "card", "uncheckedCard", service);

    KestrosImage cardImage = pageCard.getImageElement();
    assertNotNull("the card must still be built", cardImage);
    assertEquals("the image path still comes from the page", "/content/assets/photo.jpg",
            cardImage.getImagePath());
    assertNull("with no resolvable asset there is no title to show", cardImage.getAltText());
  }

  /**
   * A page with no image must not warn about a missing AssetRetrievalService. The blank-path check
   * runs first, so an instance without the service does not log once per card per page.
   */
  @Test
  public void testPageWithNoImageDoesNotWarnAboutTheMissingAssetService() throws Exception {
    ListAppender<ILoggingEvent> appender = attachAppenderToCardLogger();

    Map<String, Object> pageProperties = new HashMap<>();
    pageProperties.put("jcr:primaryType", "kes:Page");
    Resource pageResource = context.create().resource("/content/pages/no-image", pageProperties);
    BaseContentPage page = spy(pageResource.adaptTo(BaseContentPage.class));
    doReturn("").when(page).getImagePath();

    new KestrosCardImpl(page, "Read more", newDataSource(), "card", "noImageCard", null);

    assertTrue("a page with no image must not warn about the asset service",
            appender.list.stream().noneMatch(
                    event -> event.getFormattedMessage().contains("No AssetRetrievalService")));
  }

  /**
   * The defect the previous round missed: the asset resolved, but reading its properties threw, and
   * that read sat outside the guard. It escaped the constructor and blanked the whole card list.
   */
  @Test
  public void testCardStillBuildsWhenTheResolvedAssetCannotBeRead() throws Exception {
    Asset unreadable = mock(Asset.class);
    when(unreadable.getTitle()).thenThrow(new IllegalStateException("asset resolver closed"));
    AssetRetrievalService service = mock(AssetRetrievalService.class);
    when(service.getAsset("/content/assets/photo.jpg", null,
            context.resourceResolver())).thenReturn(unreadable);

    KestrosCardImpl pageCard = new KestrosCardImpl(pageWithImage(), "Read more", newDataSource(),
            "card", "unreadableAssetCard", service);

    KestrosImage cardImage = pageCard.getImageElement();
    assertNotNull("the card must still be built", cardImage);
    assertEquals("the image path still comes from the page", "/content/assets/photo.jpg",
            cardImage.getImagePath());
    assertNull("an unreadable asset yields no title", cardImage.getAltText());
  }

  /**
   * Child Pages and Tag Search build their cards from a page, and those cards have no resource of
   * their own to carry an override. The level therefore comes from the list, or the title renders
   * at a level the author never chose.
   */
  @Test
  public void testCardBuiltFromPageUsesTheHeadingLevelAuthoredOnTheList() throws Exception {
    KestrosCardImpl pageCard = new KestrosCardImpl(pageWithImage(), "Read more",
            newDataSource("h4-list", "h4"), "card", "listLevelCard", null);

    assertNotNull(pageCard.getTitleElement());
    assertEquals("h4", pageCard.getTitleElement().getHeadingType());
  }

  /**
   * A list with no level authored still renders its card titles, at the shared default.
   */
  @Test
  public void testCardBuiltFromPageFallsBackToTheDefaultWhenTheListHasNoLevel() throws Exception {
    KestrosCardImpl pageCard = new KestrosCardImpl(pageWithImage(), "Read more", newDataSource(),
            "card", "defaultLevelCard", null);

    assertNotNull(pageCard.getTitleElement());
    assertEquals("h2", pageCard.getTitleElement().getHeadingType());
  }

  /**
   * Without button text a page card has no button, and used to lead nowhere at all.
   */
  @Test
  public void testCardBuiltFromPageLeadsToThePageWithoutAButton() throws Exception {
    KestrosCardImpl pageCard = new KestrosCardImpl(pageWithImage(), null, newDataSource(),
            "card", "noButtonCard", null);

    assertNull(pageCard.getPrimaryButton());
    assertEquals("/content/pages/page.html", pageCard.getLinkHref());
  }

  /**
   * A list renders each card from its resource, so the link has to survive that trip.
   */
  @Test
  public void testPageCardStillLeadsToThePageWhenReadBackFromItsResource() throws Exception {
    KestrosCardImpl pageCard = new KestrosCardImpl(pageWithImage(), null, newDataSource(),
            "card", "readBackCard", null);
    CardStaticDataSource readBack = pageCard.toSyntheticResource(context.resourceResolver(),
            "/content/page-card-parent").adaptTo(CardStaticDataSource.class);

    assertNotNull(readBack);
    assertEquals("/content/pages/page.html", readBack.getLinkHref());
    // A button group reads an href on the card itself as a button with no text.
    assertNull(readBack.getResource().getValueMap().get("href"));
  }

  @Test
  public void testCardNotBuiltFromPageLeadsWhereItsButtonDoes() throws Exception {
    CardListStaticDataSource dataSource = newDataSource();
    KestrosButton button = new KestrosButtonImpl("Read more", "/content/elsewhere.html", null,
            AnchorTarget.SAME_WINDOW, null, null, null, null, false, dataSource, "button", null);
    KestrosCardImpl buttonCard = new KestrosCardImpl("Description", null, null,
            new KestrosButtonGroupImpl(Collections.singletonList(button), dataSource,
                    "buttonGroup", "buttonGroupElement"), dataSource, "card", "buttonCard");

    assertEquals("/content/elsewhere.html", buttonCard.getLinkHref());
  }

  @Test
  public void testCardWithNoPageAndNoButtonLeadsNowhere() throws Exception {
    KestrosCardImpl plainCard = new KestrosCardImpl("Description", null, null, null,
            newDataSource(), "card", "plainCard");

    assertNull(plainCard.getLinkHref());
  }
}
