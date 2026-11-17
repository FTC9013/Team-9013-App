package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.deadline;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

@Autonomous(name = "BioHuzz Simple Auto 1", group = "Autonomous")
public class BioHuzzAutoSimple1 extends LinearOpMode
{
  
  private Follower follower;
  private BiohuzzStarterBotLauncher launcher;
  
  private final PoseFactory poseFactory = PoseFactory.degrees();

//  private final Pose start = poseFactory.of(56, 8, -90);
//  private final Pose moveToLaunch = poseFactory.of(56, 36, -90);
//  private final Pose strafeToFlower = poseFactory.of(11.92, 33.8451, -90);
//  private final Pose curveToEnd = poseFactory.of(16.822, 94.5828, -90);
//  private final Pose curveToEndControl1 = poseFactory.of(37.8248, 72.1669, 0);
  
  private final Pose start = poseFactory.of(55.585, 8.5072, -90);
  private final Pose movetopark = poseFactory.of(13.4098, 94.934, -90);
  private final Pose movetoparkControl1 = poseFactory.of(0, 36.0982, 0);
  
  // Autonomous routine
//  public Command autoRoutine()
//  {
//    // Define commands
//    Command launch = Command.build()
//      .setStart(() -> launcher.startLaunching())
//      .setExecute(() -> launcher.feedLauncher())
//      .setEnd(endCondition -> launcher.shutdown());
//    return sequential(
//      deadline(waitMs(8000), launch),
//      follow(follower, strafeToFlower()),
//      follow(follower, curveToEnd())
//    );
//  }
  public Command autoRoutine()
  {
    Command launch = Command.build()
      .setStart(() -> launcher.startLaunching())
      .setExecute(() -> launcher.feedLauncher())
      .setEnd(endCondition -> launcher.shutdown());
    return sequential(
      deadline(waitMs(8000), launch),
      follow(follower, movetopark())
    );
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
  
  //  public Path moveToLaunch()
//  {
//    return Paths.line(start, moveToLaunch).linear(start, moveToLaunch);
//  }
//
//  public Path strafeToFlower()
//  {
//    return Paths.line(start, strafeToFlower).constant(strafeToFlower);
//  }
//
//  public Path curveToEnd()
//  {
//    return Paths.curve(strafeToFlower, curveToEndControl1, curveToEnd).constant(curveToEnd);
//  }
  public Path movetopark()
  {
    return Paths.curve(start, movetoparkControl1, movetopark).constant(movetopark);
  }
}

