package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.ivy.groups.Groups;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.deadline;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;


@Autonomous(name = "BiohuzzFlower", group = "Autonomous")
public class BioHuzzFlowerAuto extends LinearOpMode
{
  
  private Follower follower;
  private BiohuzzStarterBotLauncher launcher;
  
  private FlowerExtractor extractor;
  private BioBuzzIntaker intaker;
  
  
  private final PoseFactory poseFactory = PoseFactory.degrees();
  
  private final Pose start = poseFactory.of(56, 8, 270);
  private final Pose gotoFlower = poseFactory.of(14.3649, 46.37, 180);
  private final Pose gotoFlowerControl1 = poseFactory.of(41.687, 49.6514, 0);
  private final Pose back = poseFactory.of(16.8449, 47.147, 180);
  private final Pose forth = poseFactory.of(14.2292, 47.0376, 180);
  private final Pose gotoLaunchStart = poseFactory.of(14.2292, 47.0376, 180);
  private final Pose gotoLaunch = poseFactory.of(60.3, 130.4476, 90);
  private final Pose gotoLaunchControl1 = poseFactory.of(40.9507, 72.8435, 0);
  private final Pose gotoLaunchControl2 = poseFactory.of(14.0328, 110.8653, 0);
  private final Pose gotoLaunchControl3 = poseFactory.of(64.9482, 119.1306, 0);
  private final Pose movetoFlower = poseFactory.of(47.02, 126.8401, 90);
  private final Pose movetoFlowerControl1 = poseFactory.of(53.6676, 118.7897, 0);
  private final Pose back2 = poseFactory.of(47.02, 120.2849, 90);
  private final Pose forward2 = poseFactory.of(47.02, 126.8401, 90);
  private final Pose movetoLaunch2 = poseFactory.of(60.11, 130.4673, 90);
  private final Pose movetoLaunch2Control1 = poseFactory.of(55.9537, 109.6554, 0);
  private final Pose park = poseFactory.of(15.8748, 92.1592, 90);
  private final Pose parkControl1 = poseFactory.of(59.9695, 102.2253, 0);
  
  public Path gotoFlower()
  {
    return Paths.curve(start, gotoFlowerControl1, gotoFlower).linear(start, gotoFlower);
  }
  
  public Path back()
  {
    return Paths.line(gotoFlower, back).constant(back);
  }
  
  public Path forth()
  {
    return Paths.line(back, forth).constant(forth);
  }
  
  public Path gotoLaunch()
  {
    return Paths.curve(gotoLaunchStart, gotoLaunchControl1, gotoLaunchControl2, gotoLaunchControl3, gotoLaunch).linear(gotoLaunchStart, gotoLaunch);
  }
  
  public Path movetoFlower()
  {
    return Paths.curve(gotoLaunch, movetoFlowerControl1, movetoFlower).constant(movetoFlower);
  }
  
  public Path back2()
  {
    return Paths.line(movetoFlower, back2).constant(back2);
  }
  
  public Path forward2()
  {
    return Paths.line(back2, forward2).constant(forward2);
  }
  
  public Path movetoLaunch2()
  {
    return Paths.curve(forward2, movetoLaunch2Control1, movetoLaunch2).constant(movetoLaunch2);
  }
  
  public Path park()
  {
    return Paths.curve(movetoLaunch2, parkControl1, park).constant(park);
  }
  
  
  // Autonomous routine
  public Command autoRoutine()
  {
    // Define commands
    Command launch = Command.build()
      .setStart(() -> launcher.startLaunching())
      .setExecute(() -> launcher.feedLauncher())
      .setEnd(endCondition -> launcher.shutdown());
    Command startIntake = instant(() -> intaker.intake());
    Command stopIntake = instant(() -> intaker.stopIntake());
    Command lowerBar = instant(() -> extractor.extractDown());
    Command raiseBar = instant(() -> extractor.extractUp());
    Command tiltBar = instant(() -> extractor.emptyFlower());
    
    return sequential(
      deadline(waitMs(5000), launch),
      parallel(follow(follower, gotoFlower()), lowerBar, startIntake),
      tiltBar,
      deadline(waitMs(3000), Groups.loop(sequential(follow(follower, back()),
        follow(follower, forth())))),
      parallel(follow(follower, gotoLaunch()), stopIntake, raiseBar),
      deadline(waitMs(4000), launch),
      parallel(follow(follower, movetoFlower()), lowerBar, startIntake),
      deadline(waitMs(3000), Groups.loop(sequential(follow(follower, back2()),
        follow(follower, forward2())))),
      parallel(follow(follower, movetoLaunch2()), stopIntake, raiseBar),
      deadline(waitMs(4000), launch),
      follow(follower, park())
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
  
  
}
