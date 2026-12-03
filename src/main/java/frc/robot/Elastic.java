package frc.robot;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.networktables.PubSubOption;
import edu.wpi.first.networktables.StringPublisher;
import edu.wpi.first.networktables.StringTopic;

public final class Elastic {
   private static final StringTopic notificationTopic = NetworkTableInstance.getDefault().getStringTopic("/Elastic/RobotNotifications");
   private static final StringPublisher notificationPublisher;
   private static final StringTopic selectedTabTopic;
   private static final StringPublisher selectedTabPublisher;
   private static final ObjectMapper objectMapper;

   public static void sendNotification(Notification notification) {
      try {
         notificationPublisher.set(objectMapper.writeValueAsString(notification));
      } catch (JsonProcessingException e) {
         e.printStackTrace();
      }

   }

   public static void selectTab(String tabName) {
      selectedTabPublisher.set(tabName);
   }

   public static void selectTab(int tabIndex) {
      selectTab(Integer.toString(tabIndex));
   }

   static {
      notificationPublisher = notificationTopic.publish(PubSubOption.sendAll(true), PubSubOption.keepDuplicates(true));
      selectedTabTopic = NetworkTableInstance.getDefault().getStringTopic("/Elastic/SelectedTab");
      selectedTabPublisher = selectedTabTopic.publish(PubSubOption.keepDuplicates(true));
      objectMapper = new ObjectMapper();
   }

   public static enum NotificationLevel {
      INFO,
      WARNING,
      ERROR;

      // $FF: synthetic method
      private static NotificationLevel[] $values() {
         return new NotificationLevel[]{INFO, WARNING, ERROR};
      }
   }

   public static class Notification {
      @JsonProperty("level")
      private NotificationLevel level;
      @JsonProperty("title")
      private String title;
      @JsonProperty("description")
      private String description;
      @JsonProperty("displayTime")
      private int displayTimeMillis;
      @JsonProperty("width")
      private double width;
      @JsonProperty("height")
      private double height;

      public Notification() {
         this(Elastic.NotificationLevel.INFO, "", "");
      }

      public Notification(NotificationLevel level, String title, String description, int displayTimeMillis, double width, double height) {
         this.level = level;
         this.title = title;
         this.displayTimeMillis = displayTimeMillis;
         this.description = description;
         this.height = height;
         this.width = width;
      }

      public Notification(NotificationLevel level, String title, String description) {
         this(level, title, description, 3000, (double)350.0F, (double)-1.0F);
      }

      public Notification(NotificationLevel level, String title, String description, int displayTimeMillis) {
         this(level, title, description, displayTimeMillis, (double)350.0F, (double)-1.0F);
      }

      public Notification(NotificationLevel level, String title, String description, double width, double height) {
         this(level, title, description, 3000, width, height);
      }

      public void setLevel(NotificationLevel level) {
         this.level = level;
      }

      public NotificationLevel getLevel() {
         return this.level;
      }

      public void setTitle(String title) {
         this.title = title;
      }

      public String getTitle() {
         return this.title;
      }

      public void setDescription(String description) {
         this.description = description;
      }

      public String getDescription() {
         return this.description;
      }

      public void setDisplayTimeSeconds(double seconds) {
         this.setDisplayTimeMillis((int)Math.round(seconds * (double)1000.0F));
      }

      public void setDisplayTimeMillis(int displayTimeMillis) {
         this.displayTimeMillis = displayTimeMillis;
      }

      public int getDisplayTimeMillis() {
         return this.displayTimeMillis;
      }

      public void setWidth(double width) {
         this.width = width;
      }

      public double getWidth() {
         return this.width;
      }

      public void setHeight(double height) {
         this.height = height;
      }

      public double getHeight() {
         return this.height;
      }

      public Notification withLevel(NotificationLevel level) {
         this.level = level;
         return this;
      }

      public Notification withTitle(String title) {
         this.setTitle(title);
         return this;
      }

      public Notification withDescription(String description) {
         this.setDescription(description);
         return this;
      }

      public Notification withDisplaySeconds(double seconds) {
         return this.withDisplayMilliseconds((int)Math.round(seconds * (double)1000.0F));
      }

      public Notification withDisplayMilliseconds(int displayTimeMillis) {
         this.setDisplayTimeMillis(displayTimeMillis);
         return this;
      }

      public Notification withWidth(double width) {
         this.setWidth(width);
         return this;
      }

      public Notification withHeight(double height) {
         this.setHeight(height);
         return this;
      }

      public Notification withAutomaticHeight() {
         this.setHeight((double)-1.0F);
         return this;
      }

      public Notification withNoAutoDismiss() {
         this.setDisplayTimeMillis(0);
         return this;
      }
   }
}
