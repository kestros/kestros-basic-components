package io.kestros.cms.components.basic.core.content.videoembed;

import io.kestros.cms.components.basic.api.content.KestrosVideoEmbed;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;

@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class VideoEmbedYouTubeDataSource extends BaseSlingModelDataSource
        implements KestrosVideoEmbed {

  private static final Pattern YOUTUBE_VIDEO_ID =
          Pattern.compile("^[a-zA-Z0-9_-]{11}$");

  // embed/videoseries (a playlist) and embed/live_stream (a channel) hold a word, not a video id.
  private static final Pattern YOUTUBE_URL_ID =
          Pattern.compile(
                  "(?:youtu\\.be/|youtube\\.com/(?:watch\\?v=|embed/))"
                  + "(?!(?:videoseries|live_stream)(?![a-zA-Z0-9_-]))"
                  + "([a-zA-Z0-9_-]{11,})"
          );

  // very conservative: any angle brackets = HTML
  private static final Pattern HTML_PATTERN =
          Pattern.compile("[<>]");

  boolean isValidVideoInput(@Nullable String input) {
    if (input == null) {
      return false;
    }

    String value = input.trim();

    // Reject anything that looks like HTML.
    if (HTML_PATTERN.matcher(value).find()) {
      return false;
    }

    // A raw video ID.
    if (YOUTUBE_VIDEO_ID.matcher(value).matches()) {
      return true;
    }

    // A known YouTube URL format.
    Matcher matcher = YOUTUBE_URL_ID.matcher(value);
    return matcher.find();
  }


  @Nullable
  @Override
  public String getVideoEmbedCode() {
    if (!isValidVideoInput(getYoutubeVideo())) {
      return null;
    }

    String videoId = extractVideoId(getYoutubeVideo());
    if (StringUtils.isBlank(videoId)) {
      return null;
    }

    String src = buildEmbedUrl(videoId);
    if (StringUtils.isBlank(src)) {
      return null;
    }

    return String.format(
            "<iframe src=\"%s\" " +
                    "        style=\"width:100%%;height:100%%;border:0;\" " +
                    "        %s " +
                    "        allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; "
                    + "gyroscope; "
                    + "picture-in-picture; fullscreen\" "
                    +
                    "        referrerpolicy=\"strict-origin-when-cross-origin\">" +
                    "</iframe>",
            src,
            isAllowFullscreen() ? "allowfullscreen" : ""
    );
  }

  @Nullable
  private String getYoutubeVideo() {
    return getResource().getValueMap().get("youtubeVideo", String.class);
  }

  private boolean isMute() {
    return getResource().getValueMap().get("mute", Boolean.FALSE);
  }

  private boolean isAllowFullscreen() {
    return getResource().getValueMap().get("allowFullScreen", Boolean.TRUE);
  }

  @Nonnull
  private String buildEmbedUrl(@Nonnull String videoId) {
    String base = "https://www.youtube.com/embed/";
    List<String> params = new ArrayList<>(1);

    if (isMute()) {
      params.add("mute=1");
    }

    return base + videoId + (params.isEmpty() ? "" : "?" + String.join("&", params));
  }

  /**
   * Pulls the video id out of whatever the author typed, whole and unchanged.
   *
   * @param value Raw id, share link, embed link or watch URL.
   * @return The video id, or null when the value is blank or carries no id.
   */
  @Nullable
  private String extractVideoId(@Nullable String value) {
    String trimmed = StringUtils.trimToEmpty(value);
    if (YOUTUBE_VIDEO_ID.matcher(trimmed).matches()) {
      return trimmed;
    }

    Matcher matcher = YOUTUBE_URL_ID.matcher(trimmed);
    return matcher.find() ? matcher.group(1) : null;
  }

}
