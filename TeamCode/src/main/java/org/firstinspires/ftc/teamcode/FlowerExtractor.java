package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class FlowerExtractor
{
  public final Servo extractor;
  
  public final Telemetry telemetry;
  
  public FlowerExtractor(HardwareMap hardwareMap, Telemetry theTelemetry)
  {
    telemetry = theTelemetry;
    extractor = hardwareMap.get(Servo.class, "Extract");
    
    
  }
  
  public void extractUp()
  {
    extractor.setPosition(1);
  }
  
  public void extractDown()
  {
    extractor.setPosition(-0.9);
  }
  
  public boolean isItDown()
  {
    return extractor.getPosition() == -0.9;
  }
  
  public boolean isItUp()
  {
    return extractor.getPosition() == 1;
  }
  
  public void emptyFlower()
  {
    extractor.setPosition(-0.7);
  }
}
