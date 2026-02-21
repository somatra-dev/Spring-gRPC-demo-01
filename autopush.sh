#bin/zsh

echo -n "Enter your message: "

read message

git add .
git commit -m "${message}"
git push -u origin main