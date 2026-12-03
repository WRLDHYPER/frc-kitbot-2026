package frc.robot.Commands;

import edu.wpi.first.wpilibj.PS4Controller;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Subsystem;
import frc.robot.subsystems.DriveSubsystem;

public class Drive extends Command {
   DriveSubsystem driveSubsystem;
   PS4Controller controller;

   public Drive(DriveSubsystem driveSystem, PS4Controller driverController) {
      this.addRequirements(new Subsystem[]{driveSystem});
      this.driveSubsystem = driveSystem;
      this.controller = driverController;
   }

   public void initialize() {
   }

   public void execute() {
      this.driveSubsystem.driveArcade(-this.controller.getLeftY() * (double)1.0F, -this.controller.getRightX() * 0.8);
   }

   public void end(boolean interrupted) {
      this.driveSubsystem.driveArcade((double)0.0F, (double)0.0F);
   }

   public boolean isFinished() {
      return false;
   }
}
