package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class BioBuzzIntaker
{
  
  private DcMotor intaker = null;
  public final Telemetry telemetry;
  
  public BioBuzzIntaker(HardwareMap hardwareMap, Telemetry theTelemetry)
  {
    telemetry = theTelemetry;
    intaker = hardwareMap.get(DcMotor.class, "intake");
    
    
  }
  
  public void intake()
  {
    intaker.setPower(1);
  }
  
  public void outTake()
  {
    intaker.setPower(-1);
  }
  
  public void stopIntake()
  {
    intaker.setPower(0);
  }
  
  
}
