# ImageFolderClipBoardWriter

![Graphical User Interface (GUI)](src/main/resources/UI.png)

I have a use case where I create one image on [GIMP](https://en.wikipedia.org/wiki/GIMP) based on several images contained in the same folder. Usually, I have to open image A, copy it, paste it in GIMP, process it, open image B, copy it, paste it in GIMP, process it, open image C, copy it, paste it in GIMP, process it, and so on an so forth.

I have created a program to automate some of that. Now, after selecting the folder, all it takes is pressing a button to cause the 1st image to be copied to the clipboard. On pressing the button again, it copies the 2nd image, and so on and so forth.

The combo box gets updated automatically whenever the button is pressed and the next image is selected. It's also possible to click on the combo box to select any image and the sequence will continue from that point.

The progress bar is there to provide visual feedback and to give an idea on how far the work has progressed. Sometimes my folders only have 2 images but sometimes they have 20. 

This was written without much care because it was to solve a need I had. I had several such images to create, each requiring an entire folder of other images, so I needed to speed that up. Due to that, it's not as foolproof as I would have liked it. For example, when the 2nd-to-last image is copied, it selects the last one and the progress bar reflects that. However, when the last image is copied, the progress bar doesn't reflect that. I've decided that it would take too much additional logic to address that and I had no need for it. Also, several invalid actions just fail silently, just barely ensuring the program doesn't break.

[A few words about Maven.](https://gist.github.com/GuiRitter/1834bd024756e08ab422026a7cd24605)
