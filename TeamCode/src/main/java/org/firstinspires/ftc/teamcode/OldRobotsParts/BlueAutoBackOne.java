package org.firstinspires.ftc.teamcode.OldRobotsParts;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;

@Disabled
@Autonomous(name = "Blue Front")
public class BlueAutoBackOne extends DacodAuto
{
  public boolean amIBlue()
  {
    return true;
  }
  
  public boolean amIFront()
  {
    return true;
  }
}