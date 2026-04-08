package com.example.agrisenceai.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

// Local implementation of icons
object AgriIcons {
    // Re-implementing CameraAlt
    val CameraAlt: ImageVector
        get() {
            if (_cameraAlt != null) return _cameraAlt!!
            _cameraAlt = materialIcon(name = "CameraAlt") {
                 path(fill = SolidColor(Color.Black)) {
                    moveTo(12f, 12f)
                    curveTo(13.38f, 12f, 14.5f, 10.88f, 14.5f, 9.5f)
                    curveTo(14.5f, 8.12f, 13.38f, 7f, 12f, 7f)
                    curveTo(10.62f, 7f, 9.5f, 8.12f, 9.5f, 9.5f)
                    curveTo(9.5f, 10.88f, 10.62f, 12f, 12f, 12f)
                    close()
                    moveTo(12f, 20f)
                    curveTo(8.69f, 20f, 6f, 17.31f, 6f, 14f)
                    curveTo(6f, 12.99f, 6.3f, 12.03f, 6.83f, 11.2f)
                    lineTo(3f, 7.66f)
                    verticalLineTo(20f)
                    horizontalLineTo(21f)
                    verticalLineTo(7.66f)
                    lineTo(17.17f, 11.2f)
                    curveTo(17.7f, 12.03f, 18f, 12.99f, 18f, 14f)
                    curveTo(18f, 17.31f, 15.31f, 20f, 12f, 20f)
                    close()
                    moveTo(4f, 11f)
                    curveTo(3.45f, 11f, 3f, 11.45f, 3f, 12f)
                    verticalLineTo(18f)
                    curveTo(3f, 18.55f, 3.45f, 19f, 4f, 19f)
                    horizontalLineTo(20f)
                    curveTo(20.55f, 19f, 21f, 18.55f, 21f, 18f)
                    verticalLineTo(12f)
                    curveTo(21f, 11.45f, 20.55f, 11f, 20f, 11f)
                    horizontalLineTo(4f)
                    close()
                    moveTo(2f, 4f)
                    horizontalLineTo(6f)
                    lineTo(7.5f, 7f)
                    horizontalLineTo(16.5f)
                    lineTo(18f, 4f)
                    horizontalLineTo(22f)
                    verticalLineTo(2f)
                    horizontalLineTo(2f)
                    verticalLineTo(4f)
                    close()
                }
            }
            return _cameraAlt!!
        }
    private var _cameraAlt: ImageVector? = null

    // Adding Leaf/Eco icon path for the Splash screen logo
    val Leaf: ImageVector
        get() {
            if (_leaf != null) return _leaf!!
            _leaf = materialIcon(name = "Leaf") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(17f, 8f)
                    curveTo(8f, 10f, 5.9f, 16.17f, 3.82f, 21.34f)
                    lineTo(5.71f, 22f)
                    lineTo(6.66f, 19.7f)
                    curveTo(6.71f, 19.56f, 6.78f, 19.5f, 6.8f, 19.36f)
                    curveTo(6.85f, 19.23f, 6.93f, 19.13f, 7.01f, 18.99f)
                    curveTo(7.16f, 18.78f, 7.36f, 18.55f, 7.58f, 18.32f)
                    curveTo(7.99f, 17.91f, 8.54f, 17.55f, 9.24f, 17.29f)
                    curveTo(11.08f, 16.63f, 13.06f, 16.71f, 14.54f, 16.32f)
                    curveTo(15.06f, 16.18f, 15.54f, 15.93f, 16f, 15.61f)
                    curveTo(16.35f, 15.36f, 16.68f, 15.06f, 17f, 14.71f)
                    curveTo(17.93f, 13.67f, 18.63f, 12.33f, 19.06f, 10.87f)
                    curveTo(19.45f, 9.53f, 19.68f, 8.13f, 19.85f, 6.69f)
                    curveTo(19.98f, 5.59f, 20.06f, 4.46f, 20.1f, 3.29f)
                    lineTo(20.12f, 2f)
                    lineTo(18.91f, 2.44f)
                    curveTo(17.65f, 2.9f, 16.5f, 3.56f, 15.46f, 4.38f)
                    curveTo(14.47f, 5.16f, 13.62f, 6.1f, 12.94f, 7.15f)
                    curveTo(12.33f, 8.1f, 11.89f, 9.14f, 11.63f, 10.21f)
                    curveTo(11.37f, 11.31f, 11.31f, 12.42f, 11.45f, 13.51f)
                    curveTo(11.53f, 14.07f, 11.68f, 14.63f, 11.9f, 15.16f)
                    curveTo(10.22f, 15.7f, 9.38f, 15.58f, 8.28f, 15.82f)
                    curveTo(7.1f, 16.08f, 6.09f, 16.63f, 5.24f, 17.41f)
                    curveTo(5.24f, 17.41f, 5.24f, 17.41f, 5.24f, 17.41f)
                    curveTo(5.34f, 12.55f, 6.67f, 7.82f, 17f, 8f)
                    close()
                }
            }
            return _leaf!!
        }
    private var _leaf: ImageVector? = null

    // Storefront Icon for Vendor Login
    val Storefront: ImageVector
        get() {
            if (_storefront != null) return _storefront!!
            _storefront = materialIcon(name = "Storefront") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(20f, 4f)
                    horizontalLineTo(4f)
                    verticalLineTo(6f)
                    horizontalLineTo(20f)
                    verticalLineTo(4f)
                    close()
                    moveTo(4f, 18f)
                    verticalLineTo(20f)
                    horizontalLineTo(20f)
                    verticalLineTo(18f)
                    horizontalLineTo(4f)
                    close()
                    moveTo(20f, 9f)
                    horizontalLineTo(4f)
                    curveTo(2.9f, 9f, 2f, 9.9f, 2f, 11f)
                    verticalLineTo(12f)
                    horizontalLineTo(22f)
                    verticalLineTo(11f)
                    curveTo(22f, 9.9f, 21.1f, 9f, 20f, 9f)
                    close()
                    moveTo(4f, 14f)
                    horizontalLineTo(20f)
                    verticalLineTo(16f)
                    horizontalLineTo(4f)
                    verticalLineTo(14f)
                    close()
                }
            }
            return _storefront!!
        }
    private var _storefront: ImageVector? = null

    // Scan Icon matching user design
    val Scan: ImageVector
        get() {
            if (_scan != null) return _scan!!
            _scan = materialIcon(name = "Scan") {
                // Top Left
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f) {
                    moveTo(3f, 9f)
                    lineTo(3f, 6f)
                    curveTo(3f, 4.34f, 4.34f, 3f, 6f, 3f)
                    lineTo(9f, 3f)
                }
                // Top Right
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f) {
                    moveTo(15f, 3f)
                    lineTo(18f, 3f)
                    curveTo(19.66f, 3f, 21f, 4.34f, 21f, 6f)
                    lineTo(21f, 9f)
                }
                // Bottom Left
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f) {
                    moveTo(3f, 15f)
                    lineTo(3f, 18f)
                    curveTo(3f, 19.66f, 4.34f, 21f, 6f, 21f)
                    lineTo(9f, 21f)
                }
                // Bottom Right
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f) {
                    moveTo(15f, 21f)
                    lineTo(18f, 21f)
                    curveTo(19.66f, 21f, 21f, 19.66f, 21f, 18f)
                    lineTo(21f, 15f)
                }
                // Center Line
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f) {
                    moveTo(10f, 12f)
                    lineTo(14f, 12f)
                }
            }
            return _scan!!
        }
    private var _scan: ImageVector? = null

    // Gallery Icon
    val Gallery: ImageVector
        get() {
            if (_gallery != null) return _gallery!!
            _gallery = materialIcon(name = "Gallery") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(21f, 19f)
                    verticalLineTo(5f)
                    curveTo(21f, 3.9f, 20.1f, 3f, 19f, 3f)
                    horizontalLineTo(5f)
                    curveTo(3.9f, 3f, 3f, 3.9f, 3f, 5f)
                    verticalLineTo(19f)
                    curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f)
                    horizontalLineTo(19f)
                    curveTo(20.1f, 21f, 21f, 20.1f, 21f, 19f)
                    close()
                    moveTo(8.5f, 13.5f)
                    lineTo(11f, 16.51f)
                    lineTo(14.5f, 12f)
                    lineTo(19f, 18f)
                    horizontalLineTo(5f)
                    lineTo(8.5f, 13.5f)
                    close()
                }
            }
            return _gallery!!
        }
    private var _gallery: ImageVector? = null
    
    // Sparkle / AI Icon
    val Sparkle: ImageVector
        get() {
            if (_sparkle != null) return _sparkle!!
            _sparkle = materialIcon(name = "Sparkle") {
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f) {
                    moveTo(12f, 3f)
                    lineTo(14.5f, 9.5f)
                    lineTo(21f, 12f)
                    lineTo(14.5f, 14.5f)
                    lineTo(12f, 21f)
                    lineTo(9.5f, 14.5f)
                    lineTo(3f, 12f)
                    lineTo(9.5f, 9.5f)
                    close()
                }
                path(fill = SolidColor(Color.Black)) {
                    moveTo(17f, 6f)
                    horizontalLineTo(19f)
                    verticalLineTo(8f)
                    horizontalLineTo(17f)
                    close()
                    moveTo(5f, 16f)
                    horizontalLineTo(7f)
                    verticalLineTo(18f)
                    horizontalLineTo(5f)
                    close()
                }
            }
            return _sparkle!!
        }
    private var _sparkle: ImageVector? = null


    // Warning Icon (Triangle)
    val Warning: ImageVector
        get() {
            if (_warning != null) return _warning!!
            _warning = materialIcon(name = "Warning") {
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f) {
                    moveTo(12f, 4f)
                    lineTo(3f, 20f)
                    horizontalLineTo(21f)
                    close()
                }
                path(fill = SolidColor(Color.Black)) {
                    moveTo(11f, 10f)
                    horizontalLineTo(13f)
                    verticalLineTo(14f)
                    horizontalLineTo(11f)
                    close()
                    moveTo(11f, 16f)
                    horizontalLineTo(13f)
                    verticalLineTo(18f)
                    horizontalLineTo(11f)
                    close()
                }
            }
            return _warning!!
        }
    private var _warning: ImageVector? = null

    // Camera Icon (Small for Profile)
    val CameraSmall: ImageVector
        get() {
            if (_cameraSmall != null) return _cameraSmall!!
            _cameraSmall = materialIcon(name = "CameraSmall") {
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f) {
                    moveTo(12f, 15f)
                    curveTo(13.66f, 15f, 15f, 13.66f, 15f, 12f)
                    curveTo(15f, 10.34f, 13.66f, 9f, 12f, 9f)
                    curveTo(10.34f, 9f, 9f, 10.34f, 9f, 12f)
                    curveTo(9f, 13.66f, 10.34f, 15f, 12f, 15f)
                    close()
                    moveTo(9f, 2f)
                    lineTo(7.17f, 4f)
                    horizontalLineTo(4f)
                    curveTo(2.9f, 4f, 2f, 4.9f, 2f, 6f)
                    verticalLineTo(18f)
                    curveTo(2f, 19.1f, 2.9f, 20f, 4f, 20f)
                    horizontalLineTo(20f)
                    curveTo(21.1f, 20f, 22f, 19.1f, 22f, 18f)
                    verticalLineTo(6f)
                    curveTo(22f, 4.9f, 21.1f, 4f, 20f, 4f)
                    horizontalLineTo(16.83f)
                    lineTo(15f, 2f)
                    horizontalLineTo(9f)
                    close()
                }
            }
            return _cameraSmall!!
        }
    private var _cameraSmall: ImageVector? = null

    // Phone Icon
    val Phone: ImageVector
        get() {
            if (_phone != null) return _phone!!
            _phone = materialIcon(name = "Phone") {
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f) {
                    moveTo(6.62f, 10.79f)
                    curveTo(8.06f, 13.62f, 10.38f, 15.94f, 13.21f, 17.38f)
                    lineTo(15.41f, 15.18f)
                    curveTo(15.68f, 14.91f, 16.08f, 14.82f, 16.43f, 14.94f)
                    curveTo(17.55f, 15.31f, 18.76f, 15.51f, 20f, 15.51f)
                    curveTo(20.55f, 15.51f, 21f, 15.96f, 21f, 16.51f)
                    verticalLineTo(20f)
                    curveTo(21f, 20.55f, 20.55f, 21f, 20f, 21f)
                    curveTo(10.06f, 21f, 2f, 12.94f, 2f, 3f)
                    curveTo(2f, 2.45f, 2.45f, 2f, 3f, 2f)
                    horizontalLineTo(6.5f)
                    curveTo(7.05f, 2f, 7.5f, 2.45f, 7.5f, 3f)
                    curveTo(7.5f, 4.24f, 7.7f, 5.45f, 8.07f, 6.57f)
                    curveTo(8.18f, 6.92f, 8.1f, 7.31f, 7.82f, 7.59f)
                    lineTo(5.62f, 9.79f)
                    close()
                }
            }
            return _phone!!
        }
    private var _phone: ImageVector? = null

    // Location Pin Icon
    val LocationPin: ImageVector
        get() {
            if (_locationPin != null) return _locationPin!!
            _locationPin = materialIcon(name = "LocationPin") {
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f) {
                    moveTo(12f, 2f)
                    curveTo(8.13f, 2f, 5f, 5.13f, 5f, 9f)
                    curveTo(5f, 14.25f, 12f, 22f, 12f, 22f)
                    curveTo(12f, 22f, 19f, 14.25f, 19f, 9f)
                    curveTo(19f, 5.13f, 15.87f, 2f, 12f, 2f)
                    close()
                    moveTo(12f, 11.5f)
                    curveTo(10.62f, 11.5f, 9.5f, 10.38f, 9.5f, 9f)
                    curveTo(9.5f, 7.62f, 10.62f, 6.5f, 12f, 6.5f)
                    curveTo(13.38f, 6.5f, 14.5f, 7.62f, 14.5f, 9f)
                    curveTo(14.5f, 10.38f, 13.38f, 11.5f, 12f, 11.5f)
                    close()
                }
            }
            return _locationPin!!
        }
    private var _locationPin: ImageVector? = null

    // Edit Square Icon
    val EditSquare: ImageVector
        get() {
            if (_editSquare != null) return _editSquare!!
            _editSquare = materialIcon(name = "EditSquare") {
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f) {
                    moveTo(3f, 17.25f)
                    verticalLineTo(21f)
                    horizontalLineTo(6.75f)
                    lineTo(17.81f, 9.94f)
                    lineTo(14.06f, 6.19f)
                    lineTo(3f, 17.25f)
                    close()
                }
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f) {
                    moveTo(20.71f, 7.04f)
                    curveTo(21.1f, 6.65f, 21.1f, 6.02f, 20.71f, 5.63f)
                    lineTo(18.37f, 3.29f)
                    curveTo(17.98f, 2.9f, 17.35f, 2.9f, 16.96f, 3.29f)
                    lineTo(15.13f, 5.12f)
                    lineTo(18.88f, 8.87f)
                    lineTo(20.71f, 7.04f)
                    close()
                }
            }
            return _editSquare!!
        }
    private var _editSquare: ImageVector? = null

    // Logout Icon
    val Logout: ImageVector
        get() {
            if (_logout != null) return _logout!!
            _logout = materialIcon(name = "Logout") {
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f) {
                    moveTo(17f, 7f)
                    lineTo(15.59f, 8.41f)
                    lineTo(18.17f, 11f)
                    horizontalLineTo(9f)
                    verticalLineTo(13f)
                    horizontalLineTo(18.17f)
                    lineTo(15.59f, 15.59f)
                    lineTo(17f, 17f)
                    lineTo(22f, 12f)
                    close()
                }
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f) {
                    moveTo(4f, 5f)
                    horizontalLineTo(12f)
                    verticalLineTo(3f)
                    horizontalLineTo(4f)
                    curveTo(2.9f, 3f, 2f, 3.9f, 2f, 5f)
                    verticalLineTo(19f)
                    curveTo(2f, 20.1f, 2.9f, 21f, 4f, 21f)
                    horizontalLineTo(12f)
                    verticalLineTo(19f)
                    horizontalLineTo(4f)
                    verticalLineTo(5f)
                    close()
                }
            }
            return _logout!!
        }
    private var _logout: ImageVector? = null
    
    // Calendar Icon
    val Calendar: ImageVector
        get() {
            if (_calendar != null) return _calendar!!
            _calendar = materialIcon(name = "Calendar") {
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f) {
                    moveTo(19f, 4f)
                    horizontalLineTo(5f)
                    curveTo(3.89f, 4f, 3f, 4.9f, 3f, 6f)
                    verticalLineTo(19f)
                    curveTo(3f, 20.1f, 3.89f, 21f, 5f, 21f)
                    horizontalLineTo(19f)
                    curveTo(20.1f, 21f, 21f, 20.1f, 21f, 19f)
                    verticalLineTo(6f)
                    curveTo(21f, 4.9f, 20.1f, 4f, 19f, 4f)
                    close()
                }
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f) {
                    moveTo(16f, 2f)
                    verticalLineTo(6f)
                }
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f) {
                    moveTo(8f, 2f)
                    verticalLineTo(6f)
                }
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f) {
                    moveTo(3f, 10f)
                    horizontalLineTo(21f)
                }
            }
            return _calendar!!
        }
    private var _calendar: ImageVector? = null


    // Lock icon for password
    val Lock: ImageVector
        get() {
            if (_lock != null) return _lock!!
            _lock = materialIcon(name = "Lock") {
                path(fill = SolidColor(Color.White)) {
                    moveTo(18f, 8f)
                    horizontalLineTo(17f)
                    verticalLineTo(6f)
                    curveTo(17f, 3.24f, 14.76f, 1f, 12f, 1f)
                    curveTo(9.24f, 1f, 7f, 3.24f, 7f, 6f)
                    verticalLineTo(8f)
                    horizontalLineTo(6f)
                    curveTo(4.9f, 8f, 4f, 8.9f, 4f, 10f)
                    verticalLineTo(20f)
                    curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f)
                    horizontalLineTo(18f)
                    curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f)
                    verticalLineTo(10f)
                    curveTo(20f, 8.9f, 19.1f, 8f, 18f, 8f)
                    close()
                    moveTo(9f, 6f)
                    curveTo(9f, 4.34f, 10.34f, 3f, 12f, 3f)
                    curveTo(13.66f, 3f, 15f, 4.34f, 15f, 6f)
                    verticalLineTo(8f)
                    horizontalLineTo(9f)
                    verticalLineTo(6f)
                    close()
                    moveTo(12f, 17f)
                    curveTo(10.9f, 17f, 10f, 16.1f, 10f, 15f)
                    curveTo(10f, 13.9f, 10.9f, 13f, 12f, 13f)
                    curveTo(13.1f, 13f, 14f, 13.9f, 14f, 15f)
                    curveTo(14f, 16.1f, 13.1f, 17f, 12f, 17f)
                    close()
                }
            }
            return _lock!!
        }
    private var _lock: ImageVector? = null


    // Selfie / Smiley Icon for front camera toggle
    val Selfie: ImageVector
        get() {
            if (_selfie != null) return _selfie!!
            _selfie = materialIcon(name = "Selfie") {
                // Main circle face
                path(fill = SolidColor(Color.White)) {
                    moveTo(12f, 2f)
                    curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                    curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                    curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                    curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                    close()
                    moveTo(12f, 20f)
                    curveTo(7.59f, 20f, 4f, 16.41f, 4f, 12f)
                    curveTo(4f, 7.59f, 7.59f, 4f, 12f, 4f)
                    curveTo(16.41f, 4f, 20f, 7.59f, 20f, 12f)
                    curveTo(20f, 16.41f, 16.41f, 20f, 12f, 20f)
                    close()
                }
                // Eyes
                path(fill = SolidColor(Color.White)) {
                    moveTo(8.5f, 9.5f)
                    moveTo(15.5f, 9.5f)
                    moveTo(7f, 10.5f)
                    curveTo(7f, 9.67f, 7.67f, 9f, 8.5f, 9f)
                    curveTo(9.33f, 9f, 10f, 9.67f, 10f, 10.5f)
                    curveTo(10f, 11.33f, 9.33f, 12f, 8.5f, 12f)
                    curveTo(7.67f, 12f, 7f, 11.33f, 7f, 10.5f)
                    close()
                    moveTo(14f, 10.5f)
                    curveTo(14f, 9.67f, 14.67f, 9f, 15.5f, 9f)
                    curveTo(16.33f, 9f, 17f, 9.67f, 17f, 10.5f)
                    curveTo(17f, 11.33f, 16.33f, 12f, 15.5f, 12f)
                    curveTo(14.67f, 12f, 14f, 11.33f, 14f, 10.5f)
                    close()
                }
                // Smile
                path(fill = SolidColor(Color.White)) {
                    moveTo(12f, 18f)
                    curveTo(14.28f, 18f, 16.22f, 16.7f, 17.16f, 14.5f)
                    horizontalLineTo(6.84f)
                    curveTo(7.78f, 16.7f, 9.72f, 18f, 12f, 18f)
                    close()
                }
            }
            return _selfie!!
        }
    private var _selfie: ImageVector? = null

    // Shopping Bag Icon
    val ShoppingBag: ImageVector
        get() {
            if (_shoppingBag != null) return _shoppingBag!!
            _shoppingBag = materialIcon(name = "ShoppingBag") {
                path(fill = SolidColor(Color.White)) {
                    moveTo(19f, 6f)
                    horizontalLineTo(16f)
                    curveTo(16f, 3.79f, 14.21f, 2f, 12f, 2f)
                    curveTo(9.79f, 2f, 8f, 3.79f, 8f, 6f)
                    horizontalLineTo(5f)
                    curveTo(3.9f, 6f, 3f, 6.9f, 3f, 8f)
                    verticalLineTo(20f)
                    curveTo(3f, 21.1f, 3.9f, 22f, 5f, 22f)
                    horizontalLineTo(19f)
                    curveTo(20.1f, 22f, 21f, 21.1f, 21f, 20f)
                    verticalLineTo(8f)
                    curveTo(21f, 6.9f, 20.1f, 6f, 19f, 6f)
                    close()
                    moveTo(12f, 4f)
                    curveTo(13.1f, 4f, 14f, 4.9f, 14f, 6f)
                    horizontalLineTo(10f)
                    curveTo(10f, 4.9f, 10.9f, 4f, 12f, 4f)
                    close()
                    moveTo(12f, 13f)
                    curveTo(10.9f, 13f, 10f, 12.1f, 10f, 11f)
                    horizontalLineTo(8f)
                    curveTo(8f, 13.21f, 9.79f, 15f, 12f, 15f)
                    curveTo(14.21f, 15f, 16f, 13.21f, 16f, 11f)
                    horizontalLineTo(14f)
                    curveTo(14f, 12.1f, 13.1f, 13f, 12f, 13f)
                    close()
                }
            }
            return _shoppingBag!!
        }
    private var _shoppingBag: ImageVector? = null

    // Water Drop Icon
    val WaterDrop: ImageVector
        get() {
            if (_waterDrop != null) return _waterDrop!!
            _waterDrop = materialIcon(name = "WaterDrop") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(12f, 2f)
                    curveTo(7.8f, 7.5f, 5f, 10.9f, 5f, 14.3f)
                    curveTo(5f, 18.33f, 7.82f, 22f, 12f, 22f)
                    curveTo(16.18f, 22f, 19f, 18.33f, 19f, 14.3f)
                    curveTo(19f, 10.9f, 16.2f, 7.5f, 12f, 2f)
                    close()
                    moveTo(12f, 20f)
                    curveTo(9.5f, 20f, 7f, 17.5f, 7f, 14.3f)
                    curveTo(7f, 12f, 8.8f, 9.1f, 12f, 5.1f)
                    curveTo(15.2f, 9.1f, 17f, 12f, 17f, 14.3f)
                    curveTo(17f, 17.5f, 14.5f, 20f, 12f, 20f)
                    close()
                }
            }
            return _waterDrop!!
        }
    private var _waterDrop: ImageVector? = null

    // Double Check Icon (Symptoms)
    val DoubleCheck: ImageVector
        get() {
            if (_doubleCheck != null) return _doubleCheck!!
            _doubleCheck = materialIcon(name = "DoubleCheck") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(0.6f, 11.5f)
                    lineTo(4.8f, 15.7f)
                    lineTo(13.2f, 4.5f)
                    lineTo(11.8f, 3.1f)
                    lineTo(4.8f, 12.9f)
                    lineTo(2f, 10.1f)
                    lineTo(0.6f, 11.5f)
                    close()
                    moveTo(12.2f, 11.5f)
                    lineTo(16.4f, 15.7f)
                    lineTo(24.8f, 4.5f)
                    lineTo(23.4f, 3.1f)
                    lineTo(16.4f, 12.9f)
                    lineTo(13.6f, 10.1f)
                    lineTo(12.2f, 11.5f)
                    close()
                }
            }
            return _doubleCheck!!
        }
    private var _doubleCheck: ImageVector? = null

    // Chevron Right Icon
    val ChevronRight: ImageVector
        get() {
            if (_chevronRight != null) return _chevronRight!!
            _chevronRight = materialIcon(name = "ChevronRight") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(10f, 6f)
                    lineTo(8.59f, 7.41f)
                    lineTo(13.17f, 12f)
                    lineTo(8.59f, 16.59f)
                    lineTo(10f, 18f)
                    lineTo(16f, 12f)
                    close()
                }
            }
            return _chevronRight!!
        }
    private var _chevronRight: ImageVector? = null

    // Message / Chat Icon
    val Message: ImageVector
        get() {
            if (_message != null) return _message!!
            _message = materialIcon(name = "Message") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(20f, 2f)
                    horizontalLineTo(4f)
                    curveTo(2.9f, 2f, 2f, 2.9f, 2f, 4f)
                    verticalLineTo(22f)
                    lineTo(6f, 18f)
                    horizontalLineTo(20f)
                    curveTo(21.1f, 18f, 22f, 17.1f, 22f, 16f)
                    verticalLineTo(4f)
                    curveTo(22f, 2.9f, 21.1f, 2f, 20f, 2f)
                    close()
                    moveTo(20f, 16f)
                    horizontalLineTo(5.17f)
                    lineTo(4f, 17.17f)
                    verticalLineTo(4f)
                    horizontalLineTo(20f)
                    verticalLineTo(16f)
                    close()
                    moveTo(7f, 9f)
                    horizontalLineTo(17f)
                    verticalLineTo(11f)
                    horizontalLineTo(7f)
                    verticalLineTo(9f)
                    close()
                    moveTo(7f, 12f)
                    horizontalLineTo(14f)
                    verticalLineTo(14f)
                    horizontalLineTo(7f)
                    verticalLineTo(12f)
                    close()
                    moveTo(7f, 6f)
                    horizontalLineTo(17f)
                    verticalLineTo(8f)
                    horizontalLineTo(7f)
                    verticalLineTo(6f)
                    close()
                }
            }
            return _message!!
        }
    private var _message: ImageVector? = null

    // File Upload Icon
    val FileUpload: ImageVector
        get() {
            if (_fileUpload != null) return _fileUpload!!
            _fileUpload = materialIcon(name = "FileUpload") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(9f, 16f)
                    horizontalLineTo(15f)
                    verticalLineTo(10f)
                    horizontalLineTo(19f)
                    lineTo(12f, 3f)
                    lineTo(5f, 10f)
                    horizontalLineTo(9f)
                    verticalLineTo(16f)
                    close()
                    moveTo(5f, 18f)
                    horizontalLineTo(19f)
                    verticalLineTo(20f)
                    horizontalLineTo(5f)
                    verticalLineTo(18f)
                    close()
                }
            }
            return _fileUpload!!
        }
    private var _fileUpload: ImageVector? = null

    // Notifications Icon
    val Notifications: ImageVector
        get() {
            if (_notifications != null) return _notifications!!
            _notifications = materialIcon(name = "Notifications") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(12f, 22f)
                    curveTo(13.1f, 22f, 14f, 21.1f, 14f, 20f)
                    horizontalLineTo(10f)
                    curveTo(10f, 21.1f, 10.9f, 22f, 12f, 22f)
                    close()
                    moveTo(18f, 16f)
                    verticalLineTo(11f)
                    curveTo(18f, 7.93f, 16.37f, 5.36f, 13.5f, 4.68f)
                    verticalLineTo(4f)
                    curveTo(13.5f, 3.17f, 12.83f, 2.5f, 12f, 2.5f)
                    curveTo(11.17f, 2.5f, 10.5f, 3.17f, 10.5f, 4f)
                    verticalLineTo(4.68f)
                    curveTo(7.64f, 5.36f, 6f, 7.92f, 6f, 11f)
                    verticalLineTo(16f)
                    lineTo(4f, 18f)
                    verticalLineTo(19f)
                    horizontalLineTo(20f)
                    verticalLineTo(18f)
                    lineTo(18f, 16f)
                    close()
                }
            }
            return _notifications!!
        }
    private var _notifications: ImageVector? = null

    // Clock Icon (AccessTime alternative)
    val Clock: ImageVector
        get() {
            if (_clock != null) return _clock!!
            _clock = materialIcon(name = "Clock") {
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f) {
                    moveTo(12f, 12f)
                    lineTo(12f, 7f)
                    moveTo(12f, 12f)
                    lineTo(15f, 15f)
                    moveTo(12f, 22f)
                    curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                    curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                    curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                    curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                    close()
                }
            }
            return _clock!!
        }
    private var _clock: ImageVector? = null

    // Inventory Icon (Box alternative)
    val Inventory: ImageVector
        get() {
            if (_inventory != null) return _inventory!!
            _inventory = materialIcon(name = "Inventory") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(20f, 2f)
                    horizontalLineTo(4f)
                    curveTo(2.9f, 2f, 2.01f, 2.9f, 2.01f, 4f)
                    lineTo(2f, 20f)
                    curveTo(2f, 21.1f, 2.9f, 22f, 4f, 22f)
                    horizontalLineTo(20f)
                    curveTo(21.1f, 22f, 22f, 21.1f, 22f, 20f)
                    verticalLineTo(4f)
                    curveTo(22f, 2.9f, 21.1f, 2f, 20f, 2f)
                    close()
                    moveTo(20f, 20f)
                    horizontalLineTo(4f)
                    verticalLineTo(4f)
                    horizontalLineTo(20f)
                    verticalLineTo(20f)
                    close()
                    moveTo(15f, 11f)
                    horizontalLineTo(9f)
                    verticalLineTo(13f)
                    horizontalLineTo(15f)
                    verticalLineTo(11f)
                    close()
                }
            }
            return _inventory!!
        }
    private var _inventory: ImageVector? = null

    // ErrorCircle Icon (ErrorOutline alternative)
    val ErrorCircle: ImageVector
        get() {
            if (_errorCircle != null) return _errorCircle!!
            _errorCircle = materialIcon(name = "ErrorCircle") {
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f) {
                    moveTo(12f, 22f)
                    curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                    curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                    curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                    curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                    close()
                }
                path(fill = SolidColor(Color.Black)) {
                    moveTo(11f, 7f)
                    horizontalLineTo(13f)
                    verticalLineTo(13f)
                    horizontalLineTo(11f)
                    close()
                    moveTo(11f, 15f)
                    horizontalLineTo(13f)
                    verticalLineTo(17f)
                    horizontalLineTo(11f)
                    close()
                }
            }
            return _errorCircle!!
        }
    private var _errorCircle: ImageVector? = null

    // Info Icon
    val Info: ImageVector
        get() {
            if (_info != null) return _info!!
            _info = materialIcon(name = "Info") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(12f, 2f)
                    curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                    reflectiveCurveTo(6.48f, 22f, 12f, 22f)
                    reflectiveCurveTo(22f, 17.52f, 22f, 12f)
                    reflectiveCurveTo(17.52f, 2f, 12f, 2f)
                    close()
                    moveTo(13f, 17f)
                    horizontalLineTo(11f)
                    verticalLineTo(11f)
                    horizontalLineTo(13f)
                    verticalLineTo(17f)
                    close()
                    moveTo(13f, 9f)
                    horizontalLineTo(11f)
                    verticalLineTo(7f)
                    horizontalLineTo(13f)
                    verticalLineTo(9f)
                    close()
                }
            }
            return _info!!
        }
    private var _info: ImageVector? = null

    // CheckCircle Icon
    val CheckCircle: ImageVector
        get() {
            if (_checkCircle != null) return _checkCircle!!
            _checkCircle = materialIcon(name = "CheckCircle") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(12f, 2f)
                    curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                    reflectiveCurveTo(6.48f, 22f, 12f, 22f)
                    reflectiveCurveTo(22f, 17.52f, 22f, 12f)
                    reflectiveCurveTo(17.52f, 2f, 12f, 2f)
                    close()
                    moveTo(10f, 17f)
                    lineTo(5f, 12f)
                    lineTo(6.41f, 10.59f)
                    lineTo(10f, 14.17f)
                    lineTo(17.59f, 6.58f)
                    lineTo(19f, 8f)
                    lineTo(10f, 17f)
                    close()
                }
            }
            return _checkCircle!!
        }
    private var _checkCircle: ImageVector? = null

    // Visibility Icon
    val Visibility: ImageVector
        get() {
            if (_visibility != null) return _visibility!!
            _visibility = materialIcon(name = "Visibility") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(12f, 4.5f)
                    curveTo(7f, 4.5f, 2.73f, 7.61f, 1f, 12f)
                    curveTo(2.73f, 16.39f, 7f, 19.5f, 12f, 19.5f)
                    reflectiveCurveTo(21.27f, 16.39f, 23f, 12f)
                    curveTo(21.27f, 7.61f, 17f, 4.5f, 12f, 4.5f)
                    close()
                    moveTo(12f, 17f)
                    curveTo(9.24f, 17f, 7f, 14.76f, 7f, 12f)
                    reflectiveCurveTo(9.24f, 7f, 12f, 7f)
                    reflectiveCurveTo(17f, 9.24f, 17f, 12f)
                    reflectiveCurveTo(14.76f, 17f, 12f, 17f)
                    close()
                    moveTo(12f, 9f)
                    curveTo(10.34f, 9f, 9f, 10.34f, 9f, 12f)
                    reflectiveCurveTo(10.34f, 15f, 12f, 15f)
                    reflectiveCurveTo(15f, 13.66f, 15f, 12f)
                    reflectiveCurveTo(13.66f, 9f, 12f, 9f)
                    close()
                }
            }
            return _visibility!!
        }
    private var _visibility: ImageVector? = null

    // VisibilityOff Icon
    val VisibilityOff: ImageVector
        get() {
            if (_visibilityOff != null) return _visibilityOff!!
            _visibilityOff = materialIcon(name = "VisibilityOff") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(12f, 7f)
                    curveTo(14.76f, 7f, 17f, 9.24f, 17f, 12f)
                    curveTo(17f, 12.65f, 16.87f, 13.26f, 16.64f, 13.82f)
                    lineTo(19.56f, 16.74f)
                    curveTo(21.07f, 15.48f, 22.26f, 13.85f, 23f, 12f)
                    curveTo(21.27f, 7.61f, 17f, 4.5f, 12f, 4.5f)
                    curveTo(10.6f, 4.5f, 9.26f, 4.75f, 8.02f, 5.2f)
                    lineTo(10.18f, 7.36f)
                    curveTo(10.74f, 7.13f, 11.35f, 7f, 12f, 7f)
                    close()
                    moveTo(2f, 4.27f)
                    lineTo(4.28f, 6.55f)
                    lineTo(4.74f, 7.01f)
                    curveTo(3.08f, 8.3f, 1.78f, 10.02f, 1f, 12f)
                    curveTo(2.73f, 16.39f, 7f, 19.5f, 12f, 19.5f)
                    curveTo(13.55f, 19.5f, 15.03f, 19.2f, 16.38f, 18.66f)
                    lineTo(16.8f, 19.08f)
                    lineTo(19.73f, 22f)
                    lineTo(21f, 20.73f)
                    lineTo(3.27f, 3f)
                    lineTo(2f, 4.27f)
                    close()
                    moveTo(7.53f, 9.8f)
                    lineTo(9.08f, 11.35f)
                    curveTo(9.03f, 11.56f, 9f, 11.78f, 9f, 12f)
                    curveTo(9f, 13.66f, 10.34f, 15f, 12f, 15f)
                    curveTo(12.22f, 15f, 12.44f, 14.97f, 12.65f, 14.92f)
                    lineTo(14.2f, 16.47f)
                    curveTo(13.53f, 16.8f, 12.79f, 17f, 12f, 17f)
                    curveTo(9.24f, 17f, 7f, 14.76f, 7f, 12f)
                    curveTo(7f, 11.21f, 7.2f, 10.47f, 7.53f, 9.8f)
                    close()
                    moveTo(11.84f, 9.02f)
                    lineTo(14.99f, 12.17f)
                    lineTo(15.01f, 12.01f)
                    curveTo(15.01f, 10.35f, 13.67f, 9.01f, 12.01f, 9.01f)
                    lineTo(11.84f, 9.02f)
                    close()
                }
            }
            return _visibilityOff!!
        }
    private var _visibilityOff: ImageVector? = null

    // Store Icon
    val Store: ImageVector
        get() {
            if (_store != null) return _store!!
            _store = materialIcon(name = "Store") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(20f, 4f)
                    lineTo(4f, 4f)
                    verticalLineTo(2f)
                    horizontalLineTo(20f)
                    verticalLineTo(4f)
                    close()
                    moveTo(21f, 14f)
                    verticalLineTo(12f)
                    lineTo(20f, 7f)
                    lineTo(4f, 7f)
                    lineTo(3f, 12f)
                    verticalLineTo(14f)
                    curveTo(3f, 15.1f, 3.9f, 16f, 5f, 16f)
                    reflectiveCurveTo(7f, 15.1f, 7f, 14f)
                    curveTo(7f, 15.1f, 7.9f, 16f, 9f, 16f)
                    reflectiveCurveTo(11f, 15.1f, 11f, 14f)
                    curveTo(11f, 15.1f, 11.9f, 16f, 13f, 16f)
                    reflectiveCurveTo(15f, 15.1f, 15f, 14f)
                    curveTo(15f, 15.1f, 15.9f, 16f, 17f, 16f)
                    reflectiveCurveTo(19f, 15.1f, 19f, 14f)
                    curveTo(19f, 15.1f, 19.9f, 16f, 21f, 16f)
                    close()
                    moveTo(19f, 18f)
                    horizontalLineTo(5f)
                    verticalLineTo(22f)
                    horizontalLineTo(19f)
                    verticalLineTo(18f)
                    close()
                }
            }
            return _store!!
        }
    private var _store: ImageVector? = null

    // Thermostat Icon
    val Thermostat: ImageVector
        get() {
            if (_thermostat != null) return _thermostat!!
            _thermostat = materialIcon(name = "Thermostat") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(15f, 13f)
                    verticalLineTo(5f)
                    curveTo(15f, 3.34f, 13.66f, 2f, 12f, 2f)
                    reflectiveCurveTo(9f, 3.34f, 9f, 5f)
                    verticalLineTo(13f)
                    curveTo(7.17f, 14.42f, 6f, 16.58f, 6f, 19f)
                    curveTo(6f, 22.31f, 8.69f, 25f, 12f, 25f)
                    reflectiveCurveTo(18f, 22.31f, 18f, 19f)
                    curveTo(18f, 16.58f, 16.83f, 14.42f, 15f, 13f)
                    close()
                    moveTo(12f, 23f)
                    curveTo(9.79f, 23f, 8f, 21.21f, 8f, 19f)
                    curveTo(8f, 17.5f, 8.8f, 16.1f, 10f, 15.3f)
                    verticalLineTo(5f)
                    curveTo(10f, 3.9f, 10.9f, 3f, 12f, 3f)
                    reflectiveCurveTo(14f, 3.9f, 14f, 5f)
                    verticalLineTo(15.3f)
                    curveTo(15.2f, 16.1f, 16f, 17.5f, 16f, 19f)
                    curveTo(16f, 21.21f, 14.21f, 23f, 12f, 23f)
                    close()
                }
            }
            return _thermostat!!
        }
    private var _thermostat: ImageVector? = null

    // CloudQueue Icon
    val CloudQueue: ImageVector
        get() {
            if (_cloudQueue != null) return _cloudQueue!!
            _cloudQueue = materialIcon(name = "CloudQueue") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(19.35f, 10.04f)
                    curveTo(18.67f, 6.59f, 15.64f, 4f, 12f, 4f)
                    curveTo(9.11f, 4f, 6.6f, 5.64f, 5.35f, 8.04f)
                    curveTo(2.34f, 8.36f, 0f, 10.91f, 0f, 14f)
                    curveTo(0f, 17.31f, 2.69f, 20f, 6f, 20f)
                    horizontalLineTo(19f)
                    curveTo(21.76f, 20f, 24f, 17.76f, 24f, 15f)
                    curveTo(24f, 12.36f, 21.95f, 10.22f, 19.35f, 10.04f)
                    close()
                    moveTo(19f, 18f)
                    horizontalLineTo(6f)
                    curveTo(3.79f, 18f, 2f, 16.21f, 2f, 14f)
                    curveTo(2f, 11.95f, 3.53f, 10.24f, 5.56f, 10.03f)
                    lineTo(6.63f, 9.92f)
                    lineTo(7.13f, 8.97f)
                    curveTo(8.08f, 7.14f, 9.94f, 6f, 12f, 6f)
                    curveTo(14.62f, 6f, 16.88f, 7.86f, 17.39f, 10.43f)
                    lineTo(17.69f, 11.93f)
                    lineTo(19.22f, 12.04f)
                    curveTo(20.78f, 12.14f, 22f, 13.45f, 22f, 15f)
                    curveTo(22f, 16.65f, 20.65f, 18f, 19f, 18f)
                    close()
                }
            }
            return _cloudQueue!!
        }
    private var _cloudQueue: ImageVector? = null

    // Air Icon
    val Air: ImageVector
        get() {
            if (_air != null) return _air!!
            _air = materialIcon(name = "Air") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(13f, 19f)
                    curveTo(13f, 20.66f, 11.66f, 22f, 10f, 22f)
                    reflectiveCurveTo(7f, 20.66f, 7f, 19f)
                    horizontalLineTo(9f)
                    curveTo(9f, 19.55f, 9.45f, 20f, 10f, 20f)
                    reflectiveCurveTo(11f, 19.55f, 11f, 19f)
                    reflectiveCurveTo(10.55f, 18f, 10f, 18f)
                    horizontalLineTo(2f)
                    verticalLineTo(16f)
                    horizontalLineTo(10f)
                    curveTo(11.66f, 16f, 13f, 17.34f, 13f, 19f)
                    close()
                    moveTo(18f, 8f)
                    curveTo(18f, 9.66f, 16.66f, 11f, 15f, 11f)
                    reflectiveCurveTo(12f, 9.66f, 12f, 8f)
                    horizontalLineTo(14f)
                    curveTo(14f, 8.55f, 14.45f, 9f, 15f, 9f)
                    reflectiveCurveTo(16f, 8.55f, 16f, 8f)
                    reflectiveCurveTo(15.55f, 7f, 15f, 7f)
                    horizontalLineTo(2f)
                    verticalLineTo(5f)
                    horizontalLineTo(15f)
                    curveTo(16.66f, 5f, 18f, 6.34f, 18f, 8f)
                    close()
                    moveTo(21f, 14f)
                    curveTo(21f, 15.66f, 19.66f, 17f, 18f, 17f)
                    reflectiveCurveTo(15f, 15.66f, 15f, 14f)
                    horizontalLineTo(17f)
                    curveTo(17f, 14.55f, 17.45f, 15f, 18f, 15f)
                    reflectiveCurveTo(19f, 14.55f, 19f, 14f)
                    reflectiveCurveTo(18.55f, 13f, 18f, 13f)
                    horizontalLineTo(2f)
                    verticalLineTo(11f)
                    horizontalLineTo(18f)
                    curveTo(19.66f, 11f, 21f, 12.34f, 21f, 14f)
                    close()
                }
            }
            return _air!!
        }
    private var _air: ImageVector? = null

    // WbSunny Icon
    val WbSunny: ImageVector
        get() {
            if (_wbSunny != null) return _wbSunny!!
            _wbSunny = materialIcon(name = "WbSunny") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(6.76f, 4.84f)
                    lineTo(5.34f, 3.42f)
                    lineTo(3.42f, 5.34f)
                    lineTo(4.84f, 6.76f)
                    lineTo(6.76f, 4.84f)
                    close()
                    moveTo(12f, 3f)
                    verticalLineTo(1f)
                    horizontalLineTo(10f)
                    verticalLineTo(3f)
                    horizontalLineTo(12f)
                    close()
                    moveTo(20.58f, 5.34f)
                    lineTo(18.66f, 3.42f)
                    lineTo(17.24f, 4.84f)
                    lineTo(19.16f, 6.76f)
                     lineTo(20.58f, 5.34f)
                    close()
                    moveTo(11f, 5f)
                    curveTo(7.69f, 5f, 5f, 7.69f, 5f, 11f)
                    reflectiveCurveTo(7.69f, 17f, 11f, 17f)
                    reflectiveCurveTo(17f, 14.31f, 17f, 11f)
                    reflectiveCurveTo(14.31f, 5f, 11f, 5f)
                    close()
                    moveTo(11f, 15f)
                    curveTo(8.79f, 15f, 7f, 13.21f, 7f, 11f)
                    reflectiveCurveTo(8.79f, 7f, 11f, 7f)
                    reflectiveCurveTo(15f, 8.79f, 15f, 11f)
                    reflectiveCurveTo(13.21f, 15f, 11f, 15f)
                    close()
                    moveTo(19f, 10f)
                    horizontalLineTo(21f)
                    verticalLineTo(12f)
                    horizontalLineTo(19f)
                    verticalLineTo(10f)
                    close()
                    moveTo(17.24f, 17.16f)
                    lineTo(18.66f, 18.58f)
                    lineTo(20.58f, 16.66f)
                    lineTo(19.16f, 15.24f)
                    lineTo(17.24f, 17.16f)
                    close()
                    moveTo(10f, 19f)
                    verticalLineTo(21f)
                    horizontalLineTo(12f)
                    verticalLineTo(19f)
                    horizontalLineTo(10f)
                    close()
                    moveTo(3.42f, 16.66f)
                    lineTo(5.34f, 18.58f)
                    lineTo(6.76f, 17.16f)
                    lineTo(4.84f, 15.24f)
                    lineTo(3.42f, 16.66f)
                    close()
                    moveTo(1f, 10f)
                    horizontalLineTo(3f)
                    verticalLineTo(12f)
                    horizontalLineTo(1f)
                    verticalLineTo(10f)
                    close()
                }
            }
            return _wbSunny!!
        }
    private var _wbSunny: ImageVector? = null

    // Cloud Icon
    val Cloud: ImageVector
        get() {
            if (_cloud != null) return _cloud!!
            _cloud = materialIcon(name = "Cloud") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(19.35f, 10.04f)
                    curveTo(18.67f, 6.59f, 15.64f, 4f, 12f, 4f)
                    curveTo(9.11f, 4f, 6.6f, 5.64f, 5.35f, 8.04f)
                    curveTo(2.34f, 8.36f, 0f, 10.91f, 0f, 14f)
                    curveTo(0f, 17.31f, 2.69f, 20f, 6f, 20f)
                    horizontalLineTo(19f)
                    curveTo(21.76f, 20f, 24f, 17.76f, 24f, 15f)
                    curveTo(24f, 12.36f, 21.95f, 10.22f, 19.35f, 10.04f)
                    close()
                }
            }
            return _cloud!!
        }
    private var _cloud: ImageVector? = null

    // KeyboardArrowDown Icon
    val KeyboardArrowDown: ImageVector
        get() {
            if (_keyboardArrowDown != null) return _keyboardArrowDown!!
            _keyboardArrowDown = materialIcon(name = "KeyboardArrowDown") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(7.41f, 8.59f)
                    lineTo(12f, 13.17f)
                    lineTo(16.59f, 8.59f)
                    lineTo(18f, 10f)
                    lineTo(12f, 16f)
                    lineTo(6f, 10f)
                    lineTo(7.41f, 8.59f)
                    close()
                }
            }
            return _keyboardArrowDown!!
        }
    private var _keyboardArrowDown: ImageVector? = null

    // KeyboardArrowRight Icon
    val KeyboardArrowRight: ImageVector
        get() {
            if (_keyboardArrowRight != null) return _keyboardArrowRight!!
            _keyboardArrowRight = materialIcon(name = "KeyboardArrowRight") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(8.59f, 16.59f)
                    lineTo(13.17f, 12f)
                    lineTo(8.59f, 7.41f)
                    lineTo(10f, 6f)
                    lineTo(16f, 12f)
                    lineTo(10f, 18f)
                    lineTo(8.59f, 16.59f)
                    close()
                }
            }
            return _keyboardArrowRight!!
        }
    private var _keyboardArrowRight: ImageVector? = null

    // Thunderstorm Icon
    val Thunderstorm: ImageVector
        get() {
            if (_thunderstorm != null) return _thunderstorm!!
            _thunderstorm = materialIcon(name = "Thunderstorm") {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(18f, 14f)
                    verticalLineTo(10f)
                    curveTo(18f, 6.69f, 15.31f, 4f, 12f, 4f)
                    curveTo(9.45f, 4f, 7.26f, 5.58f, 6.34f, 7.84f)
                    curveTo(3.34f, 8.11f, 1f, 10.63f, 1f, 13.66f)
                    curveTo(1f, 16.97f, 3.69f, 19.66f, 7f, 19.66f)
                    horizontalLineTo(17f)
                    curveTo(19.76f, 19.66f, 22f, 17.42f, 22f, 14.66f)
                    curveTo(22f, 12.13f, 20.12f, 10.05f, 17.65f, 9.71f)
                    lineTo(18f, 14f)
                    close()
                    moveTo(12.75f, 21f)
                    lineTo(14.5f, 21f)
                    lineTo(11f, 26f)
                    lineTo(11f, 22.5f)
                    lineTo(9.25f, 22.5f)
                    lineTo(12.75f, 17.5f)
                    lineTo(12.75f, 21f)
                    close()
                }
            }
            return _thunderstorm!!
        }
    private var _thunderstorm: ImageVector? = null

    // AcUnit (Snow) Icon
    val AcUnit: ImageVector
        get() {
            if (_acUnit != null) return _acUnit!!
            _acUnit = materialIcon(name = "AcUnit") {
                path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f) {
                    moveTo(12f, 2f)
                    verticalLineTo(22f)
                    moveTo(22f, 12f)
                    horizontalLineTo(2f)
                    moveTo(19.07f, 4.93f)
                    lineTo(4.93f, 19.07f)
                    moveTo(19.07f, 19.07f)
                    lineTo(4.93f, 4.93f)
                }
            }
            return _acUnit!!
        }
    private var _acUnit: ImageVector? = null

    // Helper Builder
    private fun materialIcon(
        name: String,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()
    }
}
