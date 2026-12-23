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

package io.kestros.cms.components.basic.core.content.card;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.io.IOUtils;
import org.junit.Test;

/**
 * A hand-built card picks its own heading level, so none of the card dialogs offers to take the
 * list's. Danny, 2026-10-05: "remove that option. if building an adhoc card list, you can choose
 * the header per card."
 */
public class CardDialogHeadingLevelTest {

  private static final String[] DIALOGS = {"default", "page-card", "asset-card"};

  private static String read(String dialog) throws IOException {
    String path = "/libs/kestros/commons/components/content/card/datasources/" + dialog + ".json";
    try (InputStream in = CardDialogHeadingLevelTest.class.getResourceAsStream(path)) {
      assertNotNull(path, in);
      return IOUtils.toString(in, StandardCharsets.UTF_8);
    }
  }

  @Test
  public void testNoDialogOffersToInheritFromTheList() throws IOException {
    for (String dialog : DIALOGS) {
      assertFalse(dialog, read(dialog).contains("Inherit from list"));
    }
  }

  @Test
  public void testEveryDialogStartsOnH2() throws IOException {
    Pattern selected = Pattern.compile(
            "\"value\"\\s*:\\s*\"(h[1-6])\"\\s*,\\s*\"selected\"\\s*:\\s*true");
    for (String dialog : DIALOGS) {
      Matcher matcher = selected.matcher(read(dialog));
      int count = 0;
      String value = null;
      while (matcher.find()) {
        count++;
        value = matcher.group(1);
      }
      assertEquals(dialog + ": exactly one heading level is selected", 1, count);
      assertEquals(dialog, "h2", value);
    }
  }
}
