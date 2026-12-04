// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "MusicTheoryMasterCore",
    platforms: [
        .macOS(.v14),
        .iOS(.v17),
        .visionOS(.v1),
    ],
    products: [
        .library(
            name: "MusicTheoryMasterCore",
            targets: ["MusicTheoryMasterCore"]
        ),
    ],
    targets: [
        .target(
            name: "MusicTheoryMasterCore"
        ),
        .testTarget(
            name: "MusicTheoryMasterCoreTests",
            dependencies: ["MusicTheoryMasterCore"]
        ),
    ]
)
