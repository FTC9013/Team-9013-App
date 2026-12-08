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

@Autonomous(name = "1 Biohuzz auto v3", group = "Autonomous")
public class BioHuzzAutonomous extends LinearOpMode
{
  
  private Follower follower;
  private BiohuzzStarterBotLauncher launcher;
  
  private FlowerExtractor extractor;
  private BioBuzzIntaker intaker;
  
  private final PoseFactory poseFactory = PoseFactory.degrees();
  
  private final Pose start = poseFactory.of(56, 8, 90);
  private final Pose path1 = poseFactory.of(12.634, 46.3746, 180);
  private final Pose path1Control1 = poseFactory.of(41.687, 49.6514, 0);
  private final Pose point2 = poseFactory.of(10.5072, 89.0908, 180);
  private final Pose point2Control1 = poseFactory.of(44.1281, 67.2053, 0);
  
  // Autonomous routine
  public Command autoRoutine()
  {
    // Define commands
    Command launch = Command.build()
      .setStart(() -> launcher.startLaunching())
      .setExecute(() -> launcher.feedLauncher())
      .setEnd(endCondition -> launcher.shutdown());
    Command startIntake = Command.build().setStart(() -> intaker.intake());
    return sequential(
      deadline(waitMs(8000), launch),
      follow(follower, strafeToFlower()),
      deadline(startIntake),
      follow(follower, curveToEnd())
    );
  }
  
  @Override
  public void runOpMode()
  {
    launcher = new BiohuzzStarterBotLauncher(hardwareMap);
    intaker = new BioBuzzIntaker(hardwareMap, telemetry);
    extractor = new FlowerExtractor(hardwareMap, telemetry);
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
  
  /*public Path moveToLaunch()
  {
    return Paths.line(start, moveToLaunch).linear(start, moveToLaunch);
  }*/
  
  public Path strafeToFlower()
  {
    return Paths.curve(start, path1Control1, path1).linear(start, path1);
  }
  
  public Path curveToEnd()
  {
    return Paths.curve(path1, point2Control1, point2).constant(point2);
  }
}
