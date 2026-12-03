package frc.robot.Commands;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Subsystem;
import frc.robot.subsystems.FuelSubsystem;

public class Intake extends Command {
   FuelSubsystem fuelSubsystem;

   public Intake(FuelSubsystem fuelSystem) {
      this.addRequirements(new Subsystem[]{fuelSystem});
      this.fuelSubsystem = fuelSystem;
   }

   public void initialize() {
      this.fuelSubsystem.setIntakeLauncherRoller(SmartDashboard.getNumber("Intaking intake roller value", (double)8.0F));
      this.fuelSubsystem.setFeederRoller(SmartDashboard.getNumber("Intaking feeder roller value", (double)-12.0F));
   }

   public void execute() {
   }

   public void end(boolean interrupted) {
      this.fuelSubsystem.setFeederRoller((double)0.0F);
      this.fuelSubsystem.setIntakeLauncherRoller((double)0.0F);
   }

   public boolean isFinished() {
      return false;
   }
}
