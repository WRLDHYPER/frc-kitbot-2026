package frc.robot.subsystems;

import com.revrobotics.RelativeEncoder;
import com.revrobotics.spark.SparkBase;
import com.revrobotics.spark.SparkLowLevel;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig;
import com.revrobotics.spark.config.SparkMaxConfig;
import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.filter.SlewRateLimiter;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.RobotController;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj.drive.DifferentialDrive;
import edu.wpi.first.wpilibj.smartdashboard.Field2d;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Subsystem;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import java.util.function.DoubleSupplier;

public class DriveSubsystem extends SubsystemBase {
   private final SparkMax leftLeader;
   private final SparkMax leftFollower;
   private final SparkMax rightLeader;
   private final SparkMax rightFollower;
   private final RelativeEncoder leftLeaderEncoder;
   private final RelativeEncoder rightLeaderEncoder;
   private final DifferentialDrive drive;
   private final SlewRateLimiter forwardLimiter = new SlewRateLimiter((double)3.0F);
   private final SlewRateLimiter rotationLimiter = new SlewRateLimiter((double)3.0F);
   private final Field2d field = new Field2d();
   private final Timer customTimer = new Timer();
   private boolean timerRunning = false;
   private static final double AUTO_END = (double)20.0F;
   private static final double TRANSITION_END = (double)30.0F;
   private static final double ENDGAME_START = (double)130.0F;
   private static final double MAX_TIME = (double)160.0F;
   private static final double SHIFT_TIME = (double)25.0F;
   private double robotX = 8.27;
   private double robotY = 4.01;
   private double robotAngle = Math.PI;

   public double getLeftSpeedMetersPerSecond() {
      double leftrpm = this.leftLeaderEncoder.getVelocity();
      return leftrpm / (double)60.0F / 8.46 * 0.48;
   }

   public double getRightSpeedMetersPerSecond() {
      double rightrpm = this.rightLeaderEncoder.getVelocity();
      return rightrpm / (double)60.0F / 8.46 * 0.48;
   }

   public DriveSubsystem() {
      this.leftLeader = new SparkMax(6, SparkLowLevel.MotorType.kBrushless);
      this.leftFollower = new SparkMax(7, SparkLowLevel.MotorType.kBrushless);
      this.rightLeader = new SparkMax(3, SparkLowLevel.MotorType.kBrushless);
      this.rightFollower = new SparkMax(2, SparkLowLevel.MotorType.kBrushless);
      this.leftLeaderEncoder = this.leftLeader.getEncoder();
      this.rightLeaderEncoder = this.rightLeader.getEncoder();
      this.drive = new DifferentialDrive(this.leftLeader, this.rightLeader);
      this.leftLeader.setCANTimeout(250);
      this.rightLeader.setCANTimeout(250);
      this.leftFollower.setCANTimeout(250);
      this.rightFollower.setCANTimeout(250);
      SparkMaxConfig config = new SparkMaxConfig();
      config.voltageCompensation((double)12.0F);
      config.smartCurrentLimit(80);
      config.idleMode(SparkBaseConfig.IdleMode.kBrake);
      config.follow(this.leftLeader);
      this.leftFollower.configure(config, (SparkBase.ResetMode)SparkBase.ResetMode.kResetSafeParameters, (SparkBase.PersistMode)SparkBase.PersistMode.kPersistParameters);
      config.follow(this.rightLeader);
      this.rightFollower.configure(config, (SparkBase.ResetMode)SparkBase.ResetMode.kResetSafeParameters, (SparkBase.PersistMode)SparkBase.PersistMode.kPersistParameters);
      config.disableFollowerMode();
      this.rightLeader.configure(config, (SparkBase.ResetMode)SparkBase.ResetMode.kResetSafeParameters, (SparkBase.PersistMode)SparkBase.PersistMode.kPersistParameters);
      config.inverted(true);
      this.leftLeader.configure(config, (SparkBase.ResetMode)SparkBase.ResetMode.kResetSafeParameters, (SparkBase.PersistMode)SparkBase.PersistMode.kPersistParameters);
      SmartDashboard.putBoolean("Timer Start", false);
      SmartDashboard.putBoolean("Timer Reset", false);
      SmartDashboard.putBoolean("Won Auto?", false);
      SmartDashboard.putBoolean("Shift", false);
      SmartDashboard.putBoolean("Start outpost", false);
      SmartDashboard.putBoolean("Start center", false);
      SmartDashboard.putBoolean("Start right trench", false);
      SmartDashboard.putBoolean("Start left trench", false);
      SmartDashboard.putString("Match Phase", "WAITING");
      SmartDashboard.putString("Match Time", "2:40");
      SmartDashboard.putString("Phase Time", "0:20");
   }

   public void periodic() {
      double leftSpeed = this.getLeftSpeedMetersPerSecond();
      double rightSpeed = this.getRightSpeedMetersPerSecond();
      double speed = (leftSpeed + rightSpeed) / (double)2.0F;
      SmartDashboard.putString("Speed", String.format("%.2f", speed));
      SmartDashboard.putNumber("Voltage", RobotController.getBatteryVoltage());
      SmartDashboard.putData("Field", this.field);
      boolean isRed = DriverStation.getAlliance().isPresent() && DriverStation.getAlliance().get() == DriverStation.Alliance.Red;
      boolean isBlue = DriverStation.getAlliance().isPresent() && DriverStation.getAlliance().get() == DriverStation.Alliance.Blue;
      if (isRed) {
         SmartDashboard.putString("Alliance color", "Red");
      }

      if (isBlue) {
         SmartDashboard.putString("Alliance color", "Blue");
      }

      boolean playButton = SmartDashboard.getBoolean("Timer Start", false);
      boolean resetButton = SmartDashboard.getBoolean("Timer Reset", false);
      if (this.customTimer.get() >= (double)160.0F) {
         this.customTimer.stop();
         this.timerRunning = false;
         SmartDashboard.putBoolean("Timer Start", false);
      }

      if (playButton && !this.timerRunning) {
         this.customTimer.start();
         this.timerRunning = true;
      } else if (!playButton && this.timerRunning) {
         this.customTimer.stop();
         this.timerRunning = false;
      }

      if (resetButton) {
         this.customTimer.stop();
         this.customTimer.reset();
         this.timerRunning = false;
         SmartDashboard.putBoolean("Timer Start", false);
         SmartDashboard.putBoolean("Timer Reset", false);
      }

      double elapsed = this.customTimer.get();
      double totalTimeLeft = (double)160.0F - elapsed;
      int totalMinutes = (int)totalTimeLeft / 60;
      int totalSeconds = (int)totalTimeLeft % 60;
      SmartDashboard.putString("Match Time", String.format("%d:%02d", totalMinutes, totalSeconds));
      String phase;
      double phaseTimeLeft;
      if (!this.timerRunning && elapsed == (double)0.0F) {
         phase = "WAITING";
         phaseTimeLeft = (double)20.0F;
      } else if (elapsed < (double)20.0F) {
         phase = "AUTO";
         phaseTimeLeft = (double)20.0F - elapsed;
      } else if (elapsed < (double)30.0F) {
         phase = "TRANSITION";
         phaseTimeLeft = (double)30.0F - elapsed;
      } else if (elapsed < (double)130.0F) {
         phase = "TELEOP";
         phaseTimeLeft = (double)130.0F - elapsed;
      } else {
         phase = "ENDGAME";
         phaseTimeLeft = (double)160.0F - elapsed;
      }

      int phaseMinutes = (int)phaseTimeLeft / 60;
      int phaseSeconds = (int)phaseTimeLeft % 60;
      SmartDashboard.putString("Phase Time", String.format("%d:%02d", phaseMinutes, phaseSeconds));
      SmartDashboard.putString("Match Phase", phase);
      SmartDashboard.putBoolean("Timer Running", this.timerRunning);
      SmartDashboard.putBoolean("In Auto", phase.equals("AUTO"));
      SmartDashboard.putBoolean("In Transition", phase.equals("TRANSITION"));
      SmartDashboard.putBoolean("In Teleop", phase.equals("TELEOP"));
      SmartDashboard.putBoolean("In Endgame", phase.equals("ENDGAME"));
      boolean wonAuto = SmartDashboard.getBoolean("Won Auto?", false);
      boolean baseShift = wonAuto ? isRed : isBlue;
      boolean shiftState;
      if (!phase.equals("TRANSITION") && !phase.equals("ENDGAME")) {
         double shiftElapsed = elapsed < (double)30.0F ? elapsed : elapsed - (double)30.0F;
         int shiftInterval = (int)(shiftElapsed / (double)25.0F);
         shiftState = shiftInterval % 2 == 0 ? baseShift : !baseShift;
      } else {
         shiftState = true;
      }

      SmartDashboard.putBoolean("Shift", shiftState);
      String allianceColor = SmartDashboard.getString("Alliance color", "Red");
      boolean startOutpost = SmartDashboard.getBoolean("Start outpost", false);
      boolean startCenter = SmartDashboard.getBoolean("Start center", false);
      boolean startRightTrench = SmartDashboard.getBoolean("Start right trench", false);
      boolean startLeftTrench = SmartDashboard.getBoolean("Start left trench", false);
      if (startOutpost) {
         if (allianceColor.equals("Red")) {
            this.robotX = 16.08;
            this.robotY = 7.38;
            this.robotAngle = Math.PI;
         } else {
            this.robotX = 0.44;
            this.robotY = 0.67;
            this.robotAngle = (double)0.0F;
         }

         SmartDashboard.putBoolean("Start outpost", false);
      } else if (startCenter) {
         this.robotX = 8.27;
         this.robotY = 4.01;
         this.robotAngle = allianceColor.equals("Red") ? Math.PI : (double)0.0F;
         SmartDashboard.putBoolean("Start center", false);
      } else if (startRightTrench) {
         if (allianceColor.equals("Red")) {
            this.robotX = (double)13.0F;
            this.robotY = 7.67;
            this.robotAngle = Math.PI;
         } else {
            this.robotX = 3.54;
            this.robotY = 0.43;
            this.robotAngle = (double)0.0F;
         }

         SmartDashboard.putBoolean("Start right trench", false);
      } else if (startLeftTrench) {
         this.robotX = (double)13.0F;
         this.robotY = 0.43;
         this.robotAngle = Math.PI;
         SmartDashboard.putBoolean("Start left trench", false);
      }

      double TRACK_WIDTH = 0.559;
      double angularVelocity = -(rightSpeed - leftSpeed) / TRACK_WIDTH;
      this.robotAngle += angularVelocity * 0.02;
      this.robotX += speed * 0.02 * Math.cos(this.robotAngle);
      this.robotY += speed * 0.02 * Math.sin(this.robotAngle);
      this.robotX = Math.max((double)0.0F, Math.min(16.54, this.robotX));
      this.robotY = Math.max((double)0.0F, Math.min(8.02, this.robotY));
      this.field.setRobotPose(new Pose2d(this.robotX, this.robotY, new Rotation2d(this.robotAngle)));
   }

   public void driveArcade(double xSpeed, double zRotation) {
      double x = MathUtil.applyDeadband(xSpeed, 0.05);
      double z = MathUtil.applyDeadband(zRotation, 0.05);
      x = this.forwardLimiter.calculate(x);
      z = this.rotationLimiter.calculate(z);
      this.drive.arcadeDrive(-x, -z);
   }

   public Command driveArcade(DoubleSupplier xSpeed, DoubleSupplier zRotation) {
      return this.run(() -> this.driveArcade(xSpeed.getAsDouble(), zRotation.getAsDouble()));
   }

   public Command driveForwardMeters(double meters) {
      return this.run(() -> {
         double avgDistance = (this.leftLeaderEncoder.getPosition() + this.rightLeaderEncoder.getPosition()) / (double)2.0F;
         double distanceMeters = avgDistance / 8.46 * 0.48;
         if (distanceMeters < meters) {
            this.drive.arcadeDrive((double)0.5F, (double)0.0F);
         } else {
            this.drive.arcadeDrive((double)0.0F, (double)0.0F);
         }

      }).until(() -> {
         double avgDistance = (this.leftLeaderEncoder.getPosition() + this.rightLeaderEncoder.getPosition()) / (double)2.0F;
         double distanceMeters = avgDistance / 8.46 * 0.48;
         return distanceMeters >= meters;
      }).andThen(() -> this.drive.arcadeDrive((double)0.0F, (double)0.0F), new Subsystem[0]);
   }
}
