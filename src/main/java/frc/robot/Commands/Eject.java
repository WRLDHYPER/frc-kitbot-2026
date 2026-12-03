package frc.robot.Commands;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Subsystem;
import frc.robot.subsystems.FuelSubsystem;

public class Eject extends Command {
   FuelSubsystem fuelSubsystem;

   public Eject(FuelSubsystem fuelSystem) {
      this.addRequirements(new Subsystem[]{fuelSystem});
      this.fuelSubsystem = fuelSystem;
   }

   public void initialize() {
      this.fuelSubsystem.setFeederRoller(SmartDashboard.getNumber("Eject feeder roller value", (double)12.0F));
      this.fuelSubsystem.setIntakeLauncherRoller(SmartDashboard.getNumber("Eject intake roller value", (double)10.0F));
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
