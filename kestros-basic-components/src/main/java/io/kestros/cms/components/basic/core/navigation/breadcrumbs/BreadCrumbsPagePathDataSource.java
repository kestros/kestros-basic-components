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

package io.kestros.cms.components.basic.core.navigation.breadcrumbs;

import io.kestros.cms.components.basic.api.content.KestrosLink;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.navigation.KestrosBreadCrumb;
import io.kestros.cms.components.basic.api.navigation.KestrosBreadCrumbs;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.components.basic.core.content.link.KestrosLinkImpl;
import io.kestros.cms.sitebuilding.api.models.BaseContentPage;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Datasource that builds breadcrumbs from the path of the page being rendered.
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class BreadCrumbsPagePathDataSource extends BaseSlingModelDataSource
    implements KestrosBreadCrumbs {

  private static final Logger LOG =
      LoggerFactory.getLogger(BreadCrumbsPagePathDataSource.class);

  @Nonnull
  @Override
  public List<KestrosBreadCrumb> getLinkElements() {
    List<BaseContentPage> ancestorPages = getAncestorPages();
    List<KestrosBreadCrumb> crumbs = new ArrayList<>(ancestorPages.size());
    // first and last are read off the index rather than carried in flags. They used to be updated
    // inside the try, so one crumb that failed to build left every crumb after it marked "first".
    for (int index = 0; index < ancestorPages.size(); index++) {
      final BaseContentPage page = ancestorPages.get(index);
      try {
        KestrosLink link = new KestrosLinkImpl(page, this, "crumb", page.getName());
        crumbs.add(new KestrosBreadCrumbImpl(link, index == 0,
            index == ancestorPages.size() - 1, this, "crumb", page.getName()));
      } catch (ComponentConfigurationException e) {
        LOG.warn("Unable to build one breadcrumb; it is left out of the trail.", e);
      }
    }
    return crumbs;
  }

  @Nonnull
  @Override
  public List<Resource> getChildren() {
    // todo this.
    return List.of();
  }

  @Nonnull
  List<BaseContentPage> getAncestorPages() {
    List<BaseContentPage> pages = new ArrayList<>();
    BaseContentPage page = getCurrentOrContainingPage();
    while (page != null) {
      pages.add(0, page);
      try {
        page = page.getParent();
      } catch (Exception e) {
        page = null;
      }
    }
    return pages;
  }
}
