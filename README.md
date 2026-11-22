#trước khi code


#Lấy code mới nhất trên github
git checkout main
git pull origin main


git checkout -b feature/Them_Giao_Dich    # tạo nhánh riêng cho từng chức năng

#-------------------------------------------------------------------

#Sau khi code ok rồi


git add .
git commit -m "feat(transaction): thêm màn hình thêm giao dịch"

git fetch origin
git merge origin/main                        # kéo code mới của người khác về
git push -u origin feature/Them_Giao_Dich #Sau khi code xong và lưu (commit), đẩy nhánh này lên GitHub: