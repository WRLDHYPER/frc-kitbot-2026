package frc.robot;

public class Constants {
   public static final class DriveConstants {
      public static final int RIGHT_LEADER_ID = 3;
      public static final int RIGHT_FOLLOWER_ID = 2;
      public static final int LEFT_LEADER_ID = 6;
      public static final int LEFT_FOLLOWER_ID = 7;
      public static final int DRIVE_CURRENT_LIMIT = 80;
      public static final double METERS_PER_ROTATION = 0.48;
      public static final double GEAR_RATIO = 8.46;
   }

   public static final class FuelConstants {
      public static final int FEEDER_MOTOR_ID = 4;
      public static final int INTAKE_LAUNCHER_MOTOR_ID = 5;
      public static final int FEEDER_MOTOR_CURRENT_LIMIT = 60;
      public static final int LAUNCHER_MOTOR_CURRENT_LIMIT = 60;
      public static final double INTAKING_FEEDER_VOLTAGE = (double)-8.0F;
      public static final double INTAKING_INTAKE_VOLTAGE = (double)6.0F;
      public static final double EJECT_FEEDER_VOLTAGE = (double)0.2F;
      public static final double EJECT_INTAKE_VOLTAGE = (double)0.2F;
   }

   public static final class OperatorConstants {
      public static final int DRIVER_CONTROLLER_PORT = 0;
      public static final int OPERATOR_CONTROLLER_PORT = 0;
      public static final double DRIVE_SCALING = (double)1.0F;
      public static final double ROTATION_SCALING = 0.8;
      public static final double SMALL_ROTATION = 0.35;
   }
}
