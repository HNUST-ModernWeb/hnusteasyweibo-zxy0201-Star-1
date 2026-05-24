Set-Location 'C:\Users\zxy\Desktop\java实验2\java zuoye2\frontend'
$env:Path = [System.Environment]::GetEnvironmentVariable('Path','Machine') + ';' + [System.Environment]::GetEnvironmentVariable('Path','User')
npm install
npm run dev
