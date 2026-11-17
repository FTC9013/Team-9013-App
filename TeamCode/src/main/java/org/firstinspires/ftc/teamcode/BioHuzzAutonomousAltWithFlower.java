package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.deadline;
import static com.pedropathing.ivy.groups.Groups.repeat;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

@Disabled
@Autonomous(name = "2 Biohuzz Alt Auto w/ flower", group = "Autonomous")
public class BioHuzzAutonomousAltWithFlower extends LinearOpMode
{
  /* 1. waits 10 seconds
     2. launch all 4
     3.move to correct position to start out taking from flower
     4. out take flower (spin intake while moving left and right among the wall that the flower is on.)
     5.repeat step 4 until all balls are out
     6.go park
     
     other thoughts:
     ball counting sensor
     outtake command
   */
  private Follower follower;
  private BiohuzzStarterBotLauncher launcher;
  private final PoseFactory poseFactory = PoseFactory.degrees();
  private final Pose start = poseFactory.of(59.3199, 132.7032, 90);
  private final Pose setuptoflower = poseFactory.of(58.8507, 127.9254, 90);
  private final Pose firstouttake = poseFactory.of(46.4001, 126.2701, 90);
  private final Pose firstouttake2 = poseFactory.of(58.85, 127.93, 90);
  private final Pose curveToEnd = poseFactory.of(11.6347, 123.6318, 90);
  private final Pose curveToEndControl1 = poseFactory.of(63.3464, 118.8527, 0);
  
  // Autonomous routine
  public Command autoRoutine()
  {
    // Define commands
    Command launch = Command.build()
      .setStart(() -> launcher.startLaunching())
      .setExecute(() -> launcher.feedLauncher())
      .setEnd(endCondition -> launcher.shutdown());
    return sequential(
      waitMs(10000),
      deadline(waitMs(8000), launch),
      follow(follower, setuptoflower()),
      extractFlower()
    
    );
  }
  
  public Command extractFlower()
  {
    return repeat(sequential(
      follow(follower, firstouttake()),
      follow(follower, firstouttake2())
    ), 4);
  }
  
  @Override
  public void runOpMode()
  {
    launcher = new BiohuzzStarterBotLauncher(hardwareMap);
    Scheduler.reset();
    follower = Constants.create(hardwareMap);
    follower.setPose(start);
    follower.update();
    
    waitForStart();
    schedule(autoRoutine());
    
    while (opModeIsActive())
    {
      follower.update();
      Scheduler.execute();
      
      telemetry.addData("x", follower.pose().x());
      telemetry.addData("y", follower.pose().y());
      telemetry.addData("heading", follower.pose().heading());
      
      if (follower.currentPath() != null)
      {
        telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
        telemetry.addData("Path number", follower.pathIndex());
      }
      
      telemetry.update();
    }
  }
  
  public Path setuptoflower()
  {
    return Paths.line(start, setuptoflower).constant(setuptoflower);
  }
  
  public Path firstouttake()
  {
    return Paths.line(setuptoflower, firstouttake).constant(firstouttake);
  }
  
  public Path firstouttake2()
  {
    return Paths.line(firstouttake, firstouttake2).constant(firstouttake2);
  }
  
  public Path backtostart()
  {
    return Paths.line(setuptoflower, start).constant(setuptoflower);
  }
  
  public Path curveToEnd()
  {
    return Paths.curve(firstouttake2, curveToEndControl1, curveToEnd).constant(curveToEnd);
  }
}
