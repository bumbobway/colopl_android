# Imports the monkeyrunner modules used by this program
from com.android.monkeyrunner import MonkeyRunner, MonkeyDevice

# Connects to the current device, returning a MonkeyDevice object
device = MonkeyRunner.waitForConnection()

# Installs the Android package. Notice that this method returns a boolean, so you can test
# to see if the installation worked.
#device.installPackage('Colopl/bin/Colopl20111011.apk')

# sets a variable with the package's internal name
package = 'jp.colopl'

# sets a variable with the name of an Activity in the package
activity = 'jp.colopl.StartActivity'

# sets the name of the component to start
runComponent = package + '/' + activity

# Runs the component
device.startActivity(component=runComponent)

MonkeyRunner.sleep(10)

width = device.getProperty('display.width')
height = device.getProperty('display.height')

print "Width is ", width
print "Height is ", height


# Presses the Menu button
#device.press('KEYCODE_MENU','DOWN_AND_UP')

# Takes a screenshot
#result = device.takeSnapshot()

# Writes the screenshot to a file
#result.writeToFile('Colopl/shot1.png','png')