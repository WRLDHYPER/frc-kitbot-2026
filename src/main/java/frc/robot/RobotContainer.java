package frc.robot;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.filter.SlewRateLimiter;
import edu.wpi.first.wpilibj.PS4Controller;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.button.Trigger;
import frc.robot.subsystems.DriveSubsystem;
import frc.robot.subsystems.FuelSubsystem;

public class RobotContainer {
   private final DriveSubsystem driveSubsystem = new DriveSubsystem();
   private final FuelSubsystem fuelSubsystem = new FuelSubsystem();
   private final PS4Controller driverController = new PS4Controller(0);
   private final SlewRateLimiter forwardLimiter = new SlewRateLimiter((double)3.0F);
   private final SlewRateLimiter rotationLimiter = new SlewRateLimiter((double)3.0F);

   public RobotContainer() {
      this.configureBindings();
   }

   private void configureBindings() {
      this.driveSubsystem.setDefaultCommand(this.driveSubsystem.driveArcade(() -> this.forwardLimiter.calculate(MathUtil.applyDeadband(this.driverController.getLeftY(), 0.05) * (double)1.0F), () -> this.rotationLimiter.calculate(MathUtil.applyDeadband(-this.driverController.getRightX(), 0.05) * 0.8)));
      (new Trigger(() -> this.driverController.getR2Button())).whileTrue(this.driveSubsystem.driveArcade(() -> (double)0.0F, () -> -0.35));
      (new Trigger(() -> this.driverController.getL2Button())).whileTrue(this.driveSubsystem.driveArcade(() -> (double)0.0F, () -> 0.35));
      (new Trigger(() -> this.driverController.getCrossButton())).toggleOnTrue(this.fuelSubsystem.runEnd(() -> this.fuelSubsystem.intake(), () -> this.fuelSubsystem.stop()));
      (new Trigger(() -> this.driverController.getR1Button())).whileTrue(this.fuelSubsystem.runEnd(() -> this.fuelSubsystem.launch(), () -> this.fuelSubsystem.stop()));
      (new Trigger(() -> this.driverController.getCircleButton())).whileTrue(this.fuelSubsystem.runEnd(() -> this.fuelSubsystem.eject(), () -> this.fuelSubsystem.stop()));
      (new Trigger(() -> this.driverController.getTriangleButton())).toggleOnTrue(this.fuelSubsystem.runEnd(() -> this.fuelSubsystem.autoball(), () -> this.fuelSubsystem.stop()));
   }

   public Command getAutonomousCommand() {
      return this.driveSubsystem.driveForwardMeters((double)1.0F);
   }
}
