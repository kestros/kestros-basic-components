/*
 *      Copyright (C) 2020  Kestros, Inc.
 *
 *     This program is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     This program is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package io.kestros.cms.components.basic.core.lists.cardlist;

import io.kestros.cms.assets.api.services.AssetRetrievalService;
import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.cms.components.basic.api.lists.KestrosCardList;
import io.kestros.cms.components.basic.core.BaseContainerSlingModelDataSource;
import io.kestros.cms.components.basic.core.content.card.KestrosCardImpl;
import io.kestros.cms.sitebuilding.api.models.BaseComponent;
import io.kestros.cms.sitebuilding.api.models.BaseContentPage;
import io.kestros.cms.tagging.api.models.KestrosTag;
import io.kestros.cms.tagging.api.services.TagRetrievalService;
import io.kestros.commons.structuredslingmodels.exceptions.NoValidAncestorException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Datasource that builds card list entries from the pages matching the configured tags.
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class CardListTagSearchDataSource extends BaseContainerSlingModelDataSource implements
                                                                                   KestrosCardList {

  private static final Logger LOG = LoggerFactory.getLogger(CardListTagSearchDataSource.class);

  @OSGiService
  @org.apache.sling.models.annotations.Optional
  private TagRetrievalService tagRetrievalService;

  @OSGiService
  @org.apache.sling.models.annotations.Optional
  private AssetRetrievalService assetRetrievalService;

  private BaseContentPage containingPage;

  /**
   * Text shown on the read-more control of each card.
   *
   * @return Text shown on the read-more control of each card.
   */
  @Nullable
  public String getReadMoreText() {
    return getResource().getValueMap().get("readMoreText", String.class);
  }

  /**
   * Page this data source sits on.
   *
   * @return The containing page, or null when the resource has no page ancestor.
   */
  @Nullable
  BaseContentPage getContainingPage() {
    if (containingPage == null) {
      try {
        BaseComponent component = getResource().adaptTo(BaseComponent.class);
        if (component != null) {
          containingPage = component.getContainingPage();
        }
      } catch (NoValidAncestorException e) {
        return null;
      }
    }
    return containingPage;
  }

  @Nonnull
  String[] getConfiguredTags() {
    String[] tags = getResource().getValueMap().get("tags", String[].class);
    if (tags == null) {
      return new String[0];
    }
    return tags;
  }

  /**
   * Path the tag search is rooted at.
   *
   * @return The configured pagesPath, else the containing page's parent, or null when there is no
   *     containing page.
   */
  @Nullable
  String getRootPath() {
    String pagesPath = getResource().getValueMap().get("pagesPath", String.class);
    if (pagesPath != null) {
      return pagesPath;
    }
    BaseContentPage page = getContainingPage();
    if (page != null) {
      try {
        return page.getParent().getPath();
      } catch (Exception e) {
        return page.getPath();
      }
    }
    return null;
  }

  /**
   * Page the tag search is rooted at.
   *
   * @return The root page, or null when no root path resolves to one.
   */
  @Nullable
  BaseContentPage getRootPage() {
    String rootPath = getRootPath();
    if (rootPath == null) {
      return null;
    }
    Resource rootResource = getResource().getResourceResolver().getResource(rootPath);
    if (rootResource != null) {
      return rootResource.adaptTo(BaseContentPage.class);
    }
    return null;
  }

  /**
   * Child pages of the root page carrying at least one of the configured tags.
   *
   * @return Matching pages, empty when nothing is configured or nothing matches.
   */
  @Nonnull
  List<BaseContentPage> getTaggedPages() {
    List<BaseContentPage> taggedPages = new ArrayList<>();
    if (tagRetrievalService == null) {
      return taggedPages;
    }

    String[] configuredTags = getConfiguredTags();
    if (configuredTags.length == 0) {
      return taggedPages;
    }

    Set<String> filterTagPaths = new HashSet<>(Arrays.asList(configuredTags));

    BaseContentPage currentPage = getContainingPage();
    BaseContentPage rootPage = getRootPage();
    if (rootPage == null) {
      return taggedPages;
    }
    // The component's own page and the root's children describe the component, not one page, so
    // a failure reading either still reaches the caller.
    String currentPath = currentPage != null ? currentPage.getPath() : null;

    for (BaseContentPage childPage : rootPage.getChildPages()) {
      try {
        if (isTaggedSibling(childPage, currentPath, filterTagPaths)) {
          taggedPages.add(childPage);
        }
      } catch (RuntimeException e) {
        CardListSupport.logSkippedCard(LOG, childPage, getResource().getPath(), e);
      }
    }

    return taggedPages;
  }

  private boolean isTaggedSibling(@Nonnull BaseContentPage childPage,
      @Nullable String currentPath, @Nonnull Set<String> filterTagPaths) {
    if (childPage.getPath().equals(currentPath)) {
      return false;
    }
    for (KestrosTag childTag : tagRetrievalService.getTagsOnResource(childPage.getResource())) {
      if (filterTagPaths.contains(childTag.getPath())) {
        return true;
      }
    }
    return false;
  }

  @Nonnull
  @Override
  public List<KestrosCard> getCardElements() {
    // Every card in this list shares these prerequisites, so a failure among them belongs to the
    // whole component and must surface rather than render an empty list.
    IllegalStateException prerequisiteFailure = CardListSupport.componentPrerequisiteFailure(this);
    if (prerequisiteFailure != null) {
      throw prerequisiteFailure;
    }
    List<BaseContentPage> pages = new ArrayList<>(getTaggedPages());

    String sortBy = getResource().getValueMap().get("sortBy", "");
    boolean reverse = getResource().getValueMap().get("reverse", Boolean.FALSE);
    int limit;
    try {
      limit = Integer.parseInt(getResource().getValueMap().get("limit", "0"));
    } catch (NumberFormatException e) {
      limit = 0;
    }

    pages = CardListSupport.sortPages(LOG, pages, sortBy, getResource().getPath());
    if (reverse) {
      Collections.reverse(pages);
    }

    // The limit counts cards that render, so a page dropped below does not cost the list a slot.
    List<KestrosCard> cards = new ArrayList<>(pages.size());
    for (BaseContentPage page : pages) {
      if (limit > 0 && cards.size() >= limit) {
        break;
      }
      try {
        cards.add(
            new KestrosCardImpl(page,
                getReadMoreText(),
                this,
                "card",
                page.getName(),
                assetRetrievalService));
      } catch (Exception e) {
        // The prerequisites every card shares were checked above, so this failure belongs to this
        // page. Skipping in silence is what hid this for months; say which page went and why.
        CardListSupport.logSkippedCard(LOG, page, getResource().getPath(), e);
      }
    }
    return cards;
  }
}
