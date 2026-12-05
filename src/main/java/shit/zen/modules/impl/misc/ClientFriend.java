package shit.zen.modules.impl.misc;

import shit.zen.ZenFeiyu;
import shit.zen.modules.Category;
import shit.zen.modules.Module;
import shit.zen.modules.ModuleInfo;
import shit.zen.ui.notification.Notification;
import shit.zen.ui.notification.NotificationLevel;
import shit.zen.utils.TimeHelper;

@ModuleInfo(
   name = "ClientFriend",
   description = "Treat other users as friend!",
   category = Category.MISC
)
public class ClientFriend extends Module {
   public static TimeHelper attackTimer = new TimeHelper();

   @Override
   public void onDisable() {
      attackTimer.reset();
      Notification notification = new Notification(NotificationLevel.INFO, "You can attack other players after 15 seconds.", 15000L);
      ZenFeiyu.getInstance().getNotificationManager().addNotification(notification);
   }
}
