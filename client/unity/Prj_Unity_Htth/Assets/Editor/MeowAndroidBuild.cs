using System;
using System.IO;
using UnityEditor;
using UnityEditor.Build;
using UnityEditor.Build.Reporting;
using UnityEngine;

// Invoked by GameCI with -executeMethod MeowAndroidBuild.Build.
public static class MeowAndroidBuild
{
    private const string StartupScene = "Assets/Scenes/SampleScene.unity";

    public static void Build()
    {
        string output = ReadArgument("-customBuildPath");
        if (string.IsNullOrEmpty(output) || Path.GetExtension(output) != ".apk")
            throw new BuildFailedException("Pass -customBuildPath with the full Android .apk path.");
        if (Application.unityVersion != "2022.3.27f1")
            throw new BuildFailedException("This project requires Unity 2022.3.27f1.");
        if (!File.Exists(StartupScene))
            throw new BuildFailedException("The original startup scene is missing: " + StartupScene);

        EditorUserBuildSettings.buildAppBundle = false;
        PlayerSettings.Android.useCustomKeystore = false;
        PlayerSettings.Android.forceInternetPermission = true;
        PlayerSettings.SetScriptingBackend(BuildTargetGroup.Android, ScriptingImplementation.IL2CPP);
        PlayerSettings.Android.targetArchitectures = AndroidArchitecture.ARMv7 | AndroidArchitecture.ARM64;

        string outputDirectory = Path.GetDirectoryName(Path.GetFullPath(output));
        Directory.CreateDirectory(outputDirectory);

        BuildReport report = BuildPipeline.BuildPlayer(new BuildPlayerOptions
        {
            scenes = new[] { StartupScene },
            locationPathName = output,
            target = BuildTarget.Android,
            options = BuildOptions.CompressWithLz4HC
        });

        BuildSummary summary = report.summary;
        if (summary.result != BuildResult.Succeeded || summary.totalErrors != 0 || !File.Exists(output))
            throw new BuildFailedException("Android APK build failed: " + summary.result + ", errors: " + summary.totalErrors);

        Debug.Log("Android APK build succeeded: " + output + " (" + summary.totalSize + " bytes)");
    }

    private static string ReadArgument(string name)
    {
        string[] arguments = Environment.GetCommandLineArgs();
        for (int index = 0; index < arguments.Length - 1; index++)
            if (arguments[index] == name)
                return arguments[index + 1];
        return null;
    }
}
