package frc.robot.subsystems;

import com.revrobotics.spark.SparkBase;
import com.revrobotics.spark.SparkLowLevel;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkMaxConfig;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class FuelSubsystem extends SubsystemBase {
   public SparkMax feederRoller;
   public SparkMax intakeLauncherRoller;

   public FuelSubsystem() {
      this.intakeLauncherRoller = new SparkMax(5, SparkLowLevel.MotorType.kBrushless);
      this.feederRoller = new SparkMax(4, SparkLowLevel.MotorType.kBrushless);
      SparkMaxConfig feederConfig = new SparkMaxConfig();
      feederConfig.smartCurrentLimit(60);
      feederConfig.inverted(true);
      this.feederRoller.configure(feederConfig, (SparkBase.ResetMode)SparkBase.ResetMode.kResetSafeParameters, (SparkBase.PersistMode)SparkBase.PersistMode.kPersistParameters);
      SparkMaxConfig launcherConfig = new SparkMaxConfig();
      launcherConfig.smartCurrentLimit(60);
      this.intakeLauncherRoller.configure(launcherConfig, (SparkBase.ResetMode)SparkBase.ResetMode.kResetSafeParameters, (SparkBase.PersistMode)SparkBase.PersistMode.kPersistParameters);
      SmartDashboard.putNumber("Intaking feeder roller value", (double)-10F);
      SmartDashboard.putNumber("Intaking intake roller value", (double)4F);
      SmartDashboard.putNumber("Eject feeder roller value", (double)3.7F);
      SmartDashboard.putNumber("Eject intake roller value", (double)3.2F);
   }

   public void intake() {
      this.intakeLauncherRoller.setVoltage(SmartDashboard.getNumber("Intaking intake roller value", (double)8.0F));
      this.feederRoller.setVoltage(SmartDashboard.getNumber("Intaking feeder roller value", (double)-12.0F));
   }
   public void autoball(){
      this.intakeLauncherRoller.setVoltage(3.2);
      this.feederRoller.setVoltage(3.7);
   }

   public void launch() {
      this.intakeLauncherRoller.setVoltage(SmartDashboard.getNumber("Eject intake roller value", (double)10.0F));
      this.feederRoller.setVoltage(SmartDashboard.getNumber("Eject feeder roller value", (double)12.0F));
   }

   public void eject() {
      this.intakeLauncherRoller.setVoltage(-SmartDashboard.getNumber("Eject intake roller value", (double)10.0F));
      this.feederRoller.setVoltage(SmartDashboard.getNumber("Eject feeder roller value", (double)12.0F));
   }

   public void setIntakeLauncherRoller(double voltage) {
      this.intakeLauncherRoller.setVoltage(voltage);
   }

   public void setFeederRoller(double voltage) {
      this.feederRoller.setVoltage(voltage);
   }

   public void stop() {
      this.feederRoller.setVoltage((double)0.0F);
      this.intakeLauncherRoller.setVoltage((double)0.0F);
   }
}
