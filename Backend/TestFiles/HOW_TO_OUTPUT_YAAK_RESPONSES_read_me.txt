Using IntelliJ terminal (or any) to run a *script* of requests and output the results into a file:


- Verify yaak is installed in your terminal:
    - Run "yaak --version"
    - If not installed, run "npm install -g @yaakapp/cli
    - If you do not have npm, download Node.js through a browser:
        - https://nodejs.org/en/download
        - Rerun the npm command from earlier. 
        - Run "yaak --version" again to verify installation

- In Yaak in the top left there is a "+" sign inside of a circle. Click it and select "Folder".

- Repeat this but select "HTTP" instead of folder. Drag the HTTP request into your folder.
  - This will be how you make an individual request (i.e. put, post, patch, get, delete)
  - You can put several separate requests into this folder for Yaak to run using your terminal.
  - By default Yaak runs the requests in order from top down in your folder. Keep this in mind. 
  - Side Note: When producing an output file, the output will generate from the bottom up for some reason.
	i.e. the top (first) request in your folder will appear on the bottom of the output file and vice versa. 
        You will have to read the output starting at the bottom and ending on the top. 
    
- You will need something called a folder id
  - Right click you folder
  - Select "Folder Settings"
  - In the bottom right of the window that appear, there is a code. This is your folder id. Copy it. 

- In your terminal run:
   " yaak send YOUR_FOLDER_ID > results.txt "

- This command will have Yaak run your folder of requests from top down and output each request response into a file. 
- The output will be placed in the same folder as your pom.xml
- The output will look a little gross. This can be resolved with Pretty-print. But curl, and python installs are needed for your terminal.
  - Alternatively, you can view the "result_309_BE_D2_TryX.txt" file(s) to view how a manually, more nicely formatted file may look
  




